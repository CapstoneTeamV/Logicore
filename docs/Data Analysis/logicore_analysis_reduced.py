# -*- coding: utf-8 -*-
# LOGICORE — Ανάλυση ιστορικών παραγγελιών εταιρείας 3PL
# Σκοπός: εντοπισμός καθυστερήσεων, πρόβλεψη χρόνου και προφίλ παραγγελιών.
# Εγκατάσταση: py -3.14 -m pip install pandas numpy matplotlib scikit-learn

from pathlib import Path
import argparse
import numpy as np
import pandas as pd
import matplotlib.pyplot as plt
from sklearn.compose import ColumnTransformer
from sklearn.pipeline import make_pipeline
from sklearn.impute import SimpleImputer
from sklearn.preprocessing import OneHotEncoder, StandardScaler
from sklearn.linear_model import LinearRegression
from sklearn.metrics import mean_absolute_error, mean_squared_error, r2_score, silhouette_score
from sklearn.cluster import KMeans

# 1. ΕΙΣΑΓΩΓΗ ΔΕΔΟΜΕΝΩΝ -------------------------------------------------
# Η προεπιλεγμένη διαδρομή λειτουργεί ανεξάρτητα από το όνομα χρήστη.
# Προαιρετικά: --input "C:/άλλος_φάκελος/LogiCore_orders.csv"
parser = argparse.ArgumentParser()
parser.add_argument('--input', type=Path,
                    default=Path.home() / 'Downloads' / 'LogiCore_orders.csv')
args = parser.parse_args()
out = args.input.parent / 'LogiCore_Results_Filtered'
out.mkdir(exist_ok=True)
df = pd.read_csv(args.input)
print('Raw shape:', df.shape)
print('Missing values:\n', df.isna().sum())
print('Exact duplicates:', df.duplicated().sum())

# 2. ΚΑΘΑΡΙΣΜΟΣ ΔΕΔΟΜΕΝΩΝ -----------------------------------------------
# Αφαιρούμε πανομοιότυπες γραμμές. Αν υπάρχουν διαφορετικές εγγραφές
# με ίδιο Order_ID, αποκλείουμε όλες τις αντικρουόμενες εγγραφές.
df = df.drop_duplicates().copy()
conflict = df.Order_ID.duplicated(keep=False)
print('Conflicting ID rows:', conflict.sum())
df = df.loc[~conflict].copy()

# Ενοποιούμε διαφορετικές γραφές κατηγοριών και περιττά κενά.
for col in ['Priority', 'Product_Category', 'Special_Handling']:
    df[col] = df[col].str.strip().str.title()
df['Priority'] = df.Priority.where(df.Priority.isin(['Standard', 'Express']))

# Διατηρούμε την παραδοχή του αρχικού κώδικα και της R: μη θετικές
# ποσότητες θεωρούνται ελλιπείς. Χρειάζεται επιβεβαίωση για μηδενικές παλέτες.
num = ['Weight_kg', 'Volume_m3', 'Packages', 'Pallets']
for col in num:
    df.loc[df[col] <= 0, col] = np.nan

# 3. FEATURE ENGINEERING ------------------------------------------------
# Μετατρέπουμε τις ημερομηνίες σε χρονικές τιμές. Μη έγκυρες τιμές -> NaT.
dates = ['Order_Date', 'Processing_Start', 'Picking_End', 'Ready_for_Loading',
         'Actual_Loading_Date', 'Requested_Loading_Date']
for col in dates:
    df[col] = pd.to_datetime(df[col], errors='coerce')

# Υπολογίζουμε ημερολογιακές ώρες, όχι εργάσιμες ώρες ή χρόνο μεταφοράς.
def hours(start, end):
    return (df[end] - df[start]).dt.total_seconds() / 3600

# Αναμονή πριν από την επεξεργασία.
df['Queue_h'] = hours('Order_Date', 'Processing_Start')
# Χρόνος συλλογής προϊόντων.
df['Picking_h'] = hours('Processing_Start', 'Picking_End')
# Προετοιμασία μετά τη συλλογή.
df['Preparation_h'] = hours('Picking_End', 'Ready_for_Loading')
# Από ετοιμότητα έως ολοκλήρωση φόρτωσης (περιλαμβάνει και φόρτωση).
df['Loading_wait_h'] = hours('Ready_for_Loading', 'Actual_Loading_Date')
# Συνολικός χρόνος: εξαρτημένη μεταβλητή της παλινδρόμησης.
df['Lead_time_h'] = hours('Order_Date', 'Actual_Loading_Date')
# Διαθέσιμος χρόνος έως τη ζητούμενη φόρτωση.
df['Requested_window_h'] = hours('Order_Date', 'Requested_Loading_Date')
# Θετική διαφορά σημαίνει εκπρόθεσμη φόρτωση.
df['Delay_h'] = hours('Requested_Loading_Date', 'Actual_Loading_Date')

# Αποκλείουμε παραγγελίες με ελλιπή ή ασυνεπή χρονική ακολουθία.
stages = ['Queue_h', 'Picking_h', 'Preparation_h', 'Loading_wait_h']
checks = df[stages + ['Requested_window_h']]
valid = checks.notna().all(axis=1) & checks.ge(0).all(axis=1)
print('Invalid chronology rows:', (~valid).sum())
df = df.loc[valid].copy().sort_values('Order_Date')
df['Late'] = df.Delay_h > 0

# 3A. ΕΠΙΧΕΙΡΗΣΙΑΚΑ ΦΙΛΤΡΑ

# Αποκλεισμός τροφίμων και άγνωστων κατηγοριών.
df = df.loc[
    df.Product_Category.ne('Healthcare') &
    df.Product_Category.ne('Food')
].copy()

# Διατήρηση προϊόντων χωρίς ειδική διαχείριση.
df = df.loc[
    df.Special_Handling.eq('No')
].copy()

# Επιλογή περιφερειών Βόρειας Ελλάδας.
northern_regions = [
    'Central Macedonia',
    'Western Macedonia',
    'Eastern Macedonia and Thrace',
    'Epirus',
    'North Aegean'
]

df = df.loc[
    df.Destination_Region.str.strip().isin(northern_regions)
].copy()

print('Filtered orders:', len(df))



# 4. ΠΕΡΙΓΡΑΦΙΚΗ ΑΝΑΛΥΣΗ ΚΑΙ KPIs ---------------------------------------
# Ο μέσος όρος μιας boolean μεταβλητής δίνει το ποσοστό TRUE (0 έως 1).
# Στον συγκεντρωτικό πίνακα πολλαπλασιάζουμε επί 100 για ποσοστό %.
kpi_summary = pd.DataFrame({'Indicator': [
    'Total orders', 'Mean lead time (hours)', 'Late orders',
    'Late orders (%)', 'On-time orders (%)', 'Mean loading wait (hours)'],
    'Value': [len(df), df.Lead_time_h.mean(), df.Late.sum(),
              100 * df.Late.mean(), 100 * (~df.Late).mean(),
              df.Loading_wait_h.mean()]})
kpi_summary['Value'] = kpi_summary['Value'].round(2)
print(kpi_summary.to_string(index=False))
kpi_summary.to_csv(out / 'kpi_summary.csv', index=False)

# Εξετάζουμε ποιες κατηγορίες και ράμπες εμφανίζουν περισσότερες καθυστερήσεις.
# Το late_rate στα επιμέρους CSV είναι αναλογία 0-1, όχι ποσοστό 0-100.
for col in ['Priority', 'Loading_Dock', 'Product_Category']:
    summary = df.groupby(col, dropna=False).agg(
        orders=('Order_ID', 'size'), mean_hours=('Lead_time_h', 'mean'),
        late_rate=('Late', 'mean'))
    print(summary)
    summary.to_csv(out / f'kpi_{col}.csv')

# Μέση διάρκεια ανά στάδιο: βοηθά στον εντοπισμό πιθανών bottlenecks.
stage_means = df[stages].mean()
print(stage_means)
stage_means.to_csv(out / 'stage_durations.csv', header=['mean_hours'])
stage_means.plot.bar(ylabel='Hours', title='Mean stage durations')
plt.tight_layout()
plt.savefig(out / 'stage_durations.png')
plt.close()

# 5. ΠΟΛΛΑΠΛΗ ΓΡΑΜΜΙΚΗ ΠΑΛΙΝΔΡΟΜΗΣΗ ------------------------------------
# Χρησιμοποιούμε μόνο πληροφορίες διαθέσιμες κατά την καταχώριση.
# Δεν χρησιμοποιούμε μεταγενέστερους χρόνους ή τη ράμπα (data leakage).
df['Order_hour'] = df.Order_Date.dt.hour
df['Order_weekday'] = df.Order_Date.dt.dayofweek  # Δευτέρα=0, Κυριακή=6
features = num + ['Requested_window_h', 'Order_hour', 'Order_weekday']
cat = ['Customer_Industry', 'Product_Category', 'Destination_Region',
       'Priority', 'Special_Handling']
X = df[features + cat].copy()
# Μετατρέπουμε τυχόν pandas nullable strings σε συμβατές τιμές np.nan.
X[cat] = X[cat].astype(object).where(X[cat].notna(), np.nan)
y = df.Lead_time_h

# Χρονολογικός διαχωρισμός: παλαιότερες 80% για εκπαίδευση,
# νεότερες 20% για αξιολόγηση σε παραγγελίες που δεν έχει δει το μοντέλο.
split = int(0.8 * len(df))
Xtr, Xte = X.iloc[:split], X.iloc[split:]
ytr, yte = y.iloc[:split], y.iloc[split:]

# Αριθμητικές ελλείψεις: διάμεσος training set και τυποποίηση.
# Κατηγορικές ελλείψεις: Unknown. One-hot encoding με κατηγορία αναφοράς.
# Το pipeline μαθαίνει όλες τις παραμέτρους αποκλειστικά από το training set.
preprocessor = ColumnTransformer([
    ('num', make_pipeline(SimpleImputer(strategy='median'), StandardScaler()), features),
    ('cat', make_pipeline(SimpleImputer(strategy='constant', fill_value='Unknown'),
                          OneHotEncoder(handle_unknown='ignore', drop='first')), cat)
])
model = LinearRegression()
pipe = make_pipeline(preprocessor, model)
pipe.fit(Xtr, ytr)
pred = pipe.predict(Xte)

# Οι αριθμητικοί συντελεστές αφορούν μία τυπική απόκλιση του predictor.
# Εξάγουμε και συντελεστές στην αρχική κλίμακα για ευκολότερη ερμηνεία.
names = pipe[0].get_feature_names_out()
coefficients = model.coef_.copy()
scaler = pipe[0].named_transformers_['num'].named_steps['standardscaler']
raw_coefficients = coefficients.copy()
raw_coefficients[:len(features)] /= scaler.scale_
pd.DataFrame({'feature': names, 'value': coefficients,
              'original_scale_coefficient': raw_coefficients}).to_csv(
    out / 'Linear_regression_features.csv', index=False)

# 6. ΑΞΙΟΛΟΓΗΣΗ ΠΡΟΒΛΕΨΕΩΝ ----------------------------------------------
# MAE: μέσο απόλυτο σφάλμα (ώρες). RMSE: δίνει μεγαλύτερη βαρύτητα
# στα μεγάλα σφάλματα. R²: επίδοση έναντι του μέσου του test set.
def metrics(name, prediction):
    return {'model': name, 'MAE_h': mean_absolute_error(yte, prediction),
            'RMSE_h': np.sqrt(mean_squared_error(yte, prediction)),
            'R2': r2_score(yte, prediction)}

# Baseline: προβλέπουμε πάντα τη διάμεσο των χρόνων του training set.
base = np.repeat(ytr.median(), len(yte))
results = pd.DataFrame([metrics('Linear regression', pred),
                        metrics('Median baseline', base)])
print(results)
results.to_csv(out / 'regression_metrics.csv', index=False)

# Όσο πιο κοντά στη διαγώνιο, τόσο πιο κοντά στην πραγματική τιμή.
plt.scatter(yte, pred, alpha=.25, s=8)
lo, hi = min(yte.min(), pred.min()), max(yte.max(), pred.max())
plt.plot([lo, hi], [lo, hi], 'k--')
plt.xlabel('Actual hours')
plt.ylabel('Predicted hours')
plt.title('Linear regression')
plt.tight_layout()
plt.savefig(out / 'Linear_regression.png')
plt.close()

# 7. K-MEANS CLUSTERING --------------------------------------------------
# Ομαδοποιούμε βάσει φυσικών χαρακτηριστικών, όχι βάσει καθυστερήσεων.
# log1p μειώνει την ασυμμετρία, η διάμεσος συμπληρώνει ελλείψεις,
# και η τυποποίηση εξισώνει τις κλίμακες. Χρησιμοποιούμε όλο το dataset
# για την αναδρομική περιγραφή των προφίλ παραγγελιών.
Z = make_pipeline(SimpleImputer(strategy='median'), StandardScaler()).fit_transform(
    np.log1p(df[num]))
scores, wss, models = {}, {}, {}
for k in range(2, 7):
    km = KMeans(n_clusters=k, n_init=10, random_state=42).fit(Z)
    models[k] = km
    # Elbow: μικρότερη ενδοομαδική διασπορά με περισσότερες ομάδες.
    wss[k] = km.inertia_
    # Silhouette: υψηλότερη τιμή υποδηλώνει καλύτερο διαχωρισμό.
    # Κοινό δείγμα έως 2000 παραγγελιών για περιορισμό υπολογιστικού κόστους.
    scores[k] = silhouette_score(Z, km.labels_, sample_size=min(2000, len(Z)),
                                 random_state=42)

pd.Series(scores, name='silhouette').rename_axis('k').to_csv(out / 'silhouette.csv')
pd.Series(wss, name='wss').rename_axis('k').to_csv(out / 'elbow.csv')
for values, label, filename in [(scores, 'Silhouette score', 'silhouette.png'),
                                (wss, 'Within-cluster sum of squares', 'elbow.png')]:
    plt.plot(list(values), list(values.values()), marker='o')
    plt.xlabel('Number of clusters')
    plt.ylabel(label)
    plt.tight_layout()
    plt.savefig(out / filename)
    plt.close()

# Επιλέγουμε το k με το υψηλότερο Silhouette μεταξύ των τιμών που δοκιμάσαμε.
k = max(scores, key=scores.get)
print('Selected k:', k, 'Silhouette:', scores[k])
df['Cluster'] = models[k].labels_

# Περιγράφουμε τις ομάδες με διαμέσους και συγκρίνουμε εκ των υστέρων
# τους χρόνους και τις καθυστερήσεις τους. Δεν αποδεικνύουμε αιτιότητα.
profile = df.groupby('Cluster').agg(
    orders=('Order_ID', 'size'), weight_kg=('Weight_kg', 'median'),
    volume_m3=('Volume_m3', 'median'), packages=('Packages', 'median'),
    pallets=('Pallets', 'median'), mean_lead_h=('Lead_time_h', 'mean'),
    late_rate=('Late', 'mean'))
print(profile)
profile.to_csv(out / 'cluster_profiles.csv')
profile.late_rate.mul(100).plot.bar(ylabel='Late orders (%)', title='Late rate by cluster')
plt.tight_layout()
plt.savefig(out / 'cluster_late_rate.png')
plt.close()

# 8. ΕΞΑΓΩΓΗ ΑΠΟΤΕΛΕΣΜΑΤΩΝ ------------------------------------------------
# Διατηρούμε τις αρχικές ελλείψεις στο CSV για διαφάνεια. Η συμπλήρωση
# έγινε μόνο στους πίνακες εισόδου των μοντέλων, όχι στο αρχικό dataset.
df.to_csv(out / 'LogiCore_Results_Filtered.csv', index=False)
print('Results saved to:', out)