# ==============================================================================
# LogiCore 3PL - Data Analysis, DBSCAN Outliers & K-Means Clustering
# Team: Capstone Team 5
# Dataset: LogiCore_orders (1).csv (Filtered: Excludes Food & Healthcare)
# ==============================================================================

import pandas as pd
import numpy as np
import matplotlib.pyplot as plt
import seaborn as sns

from sklearn.preprocessing import StandardScaler
from sklearn.neighbors import NearestNeighbors
from sklearn.cluster import DBSCAN, KMeans
from sklearn.metrics import silhouette_score

# Ρυθμίσεις γραφημάτων για ελληνικούς χαρακτήρες
plt.rcParams['font.sans-serif'] = ['DejaVu Sans']
plt.rcParams['axes.unicode_minus'] = False
sns.set_theme(style="whitegrid")

# ------------------------------------------------------------------------------
# 1. Φόρτωση, Καθαρισμός & Φιλτράρισμα (Εξαίρεση Food & Healthcare)
# ------------------------------------------------------------------------------
df_raw = pd.read_csv('LogiCore_orders (1).csv')
print(f"Αρχικές γραμμές: {len(df_raw)}")

# Αφαίρεση διπλότυπων εγγραφών (50 διπλότυπα Order_ID)
df = df_raw.drop_duplicates().copy()
print(f"Μετά την αφαίρεση διπλότυπων: {len(df)}")

# Καθαρισμός κειμένου (πεζά/κεφαλαία & κενά)
for col in ['Product_Category', 'Priority', 'Special_Handling']:
    df[col] = df[col].str.strip().str.title()

# Φιλτράρισμα: αφαιρούμε Food και Healthcare
df = df[~df['Product_Category'].isin(['Food', 'Healthcare'])].copy()
print(f"Μετά το φιλτράρισμα (χωρίς Food & Healthcare): {len(df)}")

# Μετατροπή ημερομηνιών σε datetime
date_cols = [
    'Order_Date', 'Processing_Start', 'Picking_End',
    'Ready_for_Loading', 'Requested_Loading_Date', 'Actual_Loading_Date'
]
for col in date_cols:
    df[col] = pd.to_datetime(df[col], errors='coerce')

# Feature Engineering: υπολογισμός χρονικών διαφορών σε ώρες
df['Wait_for_Dock_h'] = (df['Actual_Loading_Date'] - df['Ready_for_Loading']).dt.total_seconds() / 3600
df['Total_Lead_Time_h'] = (df['Actual_Loading_Date'] - df['Order_Date']).dt.total_seconds() / 3600
df['Delay_h'] = (df['Actual_Loading_Date'] - df['Requested_Loading_Date']).dt.total_seconds() / 3600
df['Is_Late'] = (df['Delay_h'] > 0).astype(int)

print(f"Συνολικό ποσοστό καθυστερήσεων: {df['Is_Late'].mean() * 100:.2f}% ({df['Is_Late'].sum()} / {len(df)})")
print(f"Μέση καθυστέρηση: {df['Delay_h'].mean():.2f}h | Μέγιστη: {df['Delay_h'].max():.1f}h")

# ------------------------------------------------------------------------------
# 2. Διερευνητική Ανάλυση (EDA) & Εξαγωγή Διαγραμμάτων 1 & 2
# ------------------------------------------------------------------------------
# Εικόνα 1: Ιστογράμματα (30 bins) για τις 4 ενεργές κατηγορίες (2x2 grid)
fig, axes = plt.subplots(2, 2, figsize=(13, 8.5))
categories = ['Electronics', 'Furniture', 'Industrial', 'Textiles']

for ax, cat in zip(axes.flatten(), categories):
    subset = df[df['Product_Category'] == cat]['Total_Lead_Time_h']
    ax.hist(subset, bins=30, color='steelblue', edgecolor='black', alpha=0.75)
    ax.axvline(subset.mean(), color='red', linestyle='--', linewidth=1.5, label=f'Mean: {subset.mean():.1f}h')
    ax.axvline(subset.median(), color='green', linestyle=':', linewidth=1.5, label=f'Median: {subset.median():.1f}h')
    ax.set_title(f'Κατανομή Lead Time: {cat} (n={len(subset)})', fontsize=11, fontweight='bold')
    ax.set_xlabel('Συνολικός Χρόνος (ώρες)')
    ax.set_ylabel('Συχνότητα')
    ax.legend(fontsize=9)

plt.suptitle(
    'Ιστογράμματα (30 bins) Συνολικού Χρόνου Διεκπεραίωσης ανά Κατηγορία (Χωρίς Food & Healthcare)',
    fontsize=13, fontweight='bold'
)
plt.tight_layout(rect=[0, 0, 1, 0.95])
plt.savefig('filt_fig1_histograms.png', dpi=150)
plt.close()

# Εικόνα 2: Boxplot ανά ράμπα (D1–D4) & Bar chart Special Handling / Priority
fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(14, 5))

sns.boxplot(
    data=df, x='Loading_Dock', y='Wait_for_Dock_h',
    order=['D1', 'D2', 'D3', 'D4'], ax=ax1, palette='Set2'
)
ax1.set_title('Χρόνος Αναμονής στη Ράμπα Φόρτωσης (D1–D4)', fontsize=12, fontweight='bold')
ax1.set_xlabel('Ράμπα Φόρτωσης')
ax1.set_ylabel('Χρόνος Αναμονής (ώρες)')

ct = (
    df.dropna(subset=['Special_Handling', 'Priority'])
    .groupby(['Special_Handling', 'Priority'])['Is_Late']
    .mean()
    .unstack() * 100
)
ct.plot(kind='bar', ax=ax2, color=['#d9534f', '#5bc0de'], edgecolor='black')
ax2.set_title('Ποσοστό Καθυστερήσεων (%) ανά Special Handling & Priority', fontsize=12, fontweight='bold')
ax2.set_xlabel('Ειδική Διαχείριση (Special Handling)')
ax2.set_ylabel('Ποσοστό Καθυστερήσεων (%)')
ax2.set_xticklabels(ax2.get_xticklabels(), rotation=0)
ax2.legend(title='Priority')

plt.tight_layout()
plt.savefig('filt_fig2_dock_delays.png', dpi=150)
plt.close()

# ------------------------------------------------------------------------------
# 3. Εντοπισμός Ακραιοτήτων (DBSCAN με k-Distance Graph)
# ------------------------------------------------------------------------------
features = ['Weight_kg', 'Volume_m3', 'Packages', 'Pallets', 'Total_Lead_Time_h', 'Wait_for_Dock_h']
df_model = df.dropna(subset=features).copy()
print(f"\nΠλήρεις εγγραφές για μοντελοποίηση: {len(df_model)}")

scaler = StandardScaler()
X_scaled = scaler.fit_transform(df_model[features])

# Εικόνα 3: k-Distance Graph (k=10)
nbrs = NearestNeighbors(n_neighbors=10).fit(X_scaled)
distances, _ = nbrs.kneighbors(X_scaled)
k_distances = np.sort(distances[:, 9])

fig, ax = plt.subplots(figsize=(9, 4.5))
ax.plot(k_distances, color='navy', linewidth=1.8)
ax.axhline(y=1.5, color='red', linestyle='--', label='Επιλεγμένο όριο ε ≈ 1.5')
ax.set_title('k-Distance Graph (k=10) για επιλογή ακτίνας ε στον DBSCAN', fontsize=12, fontweight='bold')
ax.set_xlabel('Σημεία Δεδομένων (ταξινομημένα)')
ax.set_ylabel('Απόσταση στον 10ο κοντινότερο γείτονα')
ax.legend()
plt.tight_layout()
plt.savefig('filt_fig3_kdistance.png', dpi=150)
plt.close()

# Εκτέλεση DBSCAN (ε = 1.5, min_samples = 10)
dbscan = DBSCAN(eps=1.5, min_samples=10)
df_model['DBSCAN_Label'] = dbscan.fit_predict(X_scaled)

n_outliers = (df_model['DBSCAN_Label'] == -1).sum()
print(f"DBSCAN Outliers (ετικέτα -1): {n_outliers} ({n_outliers / len(df_model) * 100:.2f}%)")

df_inliers = df_model[df_model['DBSCAN_Label'] != -1].copy()
X_inliers_scaled = scaler.fit_transform(df_inliers[features])

# ------------------------------------------------------------------------------
# 4. Ομαδοποίηση Παραγγελιών (K-Means με Elbow & Silhouette)
# ------------------------------------------------------------------------------
K_range = range(2, 9)
inertias, sil_scores = [], []

for K in K_range:
    km = KMeans(n_clusters=K, random_state=42, n_init=10)
    labels = km.fit_predict(X_inliers_scaled)
    inertias.append(km.inertia_)
    sil_scores.append(silhouette_score(X_inliers_scaled, labels, sample_size=3000, random_state=42))

# Εικόνα 4: Elbow & Silhouette Score
fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(13, 4.5))
ax1.plot(K_range, inertias, 'bo-', linewidth=2)
ax1.set_title('Elbow Method (Inertia) για K-Means', fontsize=12, fontweight='bold')
ax1.set_xlabel('Αριθμός Clusters (K)')
ax1.set_ylabel('Inertia (WCSS)')

ax2.plot(K_range, sil_scores, 'go-', linewidth=2)
ax2.set_title('Silhouette Score ανά Αριθμό Clusters (K)', fontsize=12, fontweight='bold')
ax2.set_xlabel('Αριθμός Clusters (K)')
ax2.set_ylabel('Silhouette Score')
plt.tight_layout()
plt.savefig('filt_fig4_elbow_sil.png', dpi=150)
plt.close()

# Τελικό μοντέλο K-Means (K=4)
km_final = KMeans(n_clusters=4, random_state=42, n_init=10)
df_inliers['Cluster'] = km_final.fit_predict(X_inliers_scaled)

cluster_summary = df_inliers.groupby('Cluster').agg(
    count=('Order_ID', 'count'),
    avg_weight=('Weight_kg', 'mean'),
    avg_wait=('Wait_for_Dock_h', 'mean'),
    avg_lead_time=('Total_Lead_Time_h', 'mean'),
    Late_Rate_pct=('Is_Late', lambda x: x.mean() * 100)
)
print("\nΣύνοψη Clusters (K=4):")
print(cluster_summary)

# Εικόνα 5: Scatter plot (Βάρος vs Lead Time) & % Καθυστερήσεων ανά Cluster
fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(14, 5.5))

sns.scatterplot(
    data=df_inliers.sample(2000, random_state=42),
    x='Weight_kg', y='Total_Lead_Time_h', hue='Cluster', palette='tab10',
    alpha=0.7, s=35, ax=ax1
)
ax1.set_title('Ομάδες Παραγγελιών (K=4): Βάρος vs Συνολικός Χρόνος', fontsize=11, fontweight='bold')
ax1.set_xlabel('Βάρος (kg)')
ax1.set_ylabel('Συνολικός Χρόνος Διεκπεραίωσης (ώρες)')

cluster_summary['Late_Rate_pct'].plot(
    kind='bar', ax=ax2, color=['#1f77b4', '#ff7f0e', '#2ca02c', '#d62728'], edgecolor='black'
)
ax2.set_title('Ποσοστό Καθυστερήσεων (%) ανά Cluster', fontsize=11, fontweight='bold')
ax2.set_xlabel('Cluster')
ax2.set_ylabel('Ποσοστό Καθυστερήσεων (%)')
ax2.set_xticklabels(
    [f'Cluster {i}\n(n={int(cluster_summary.loc[i, "count"])})' for i in cluster_summary.index],
    rotation=0
)
for i, v in enumerate(cluster_summary['Late_Rate_pct']):
    ax2.text(i, v + 1.5, f'{v:.1f}%', ha='center', fontweight='bold')
ax2.set_ylim(0, 105)

plt.tight_layout()
plt.savefig('filt_fig5_clusters.png', dpi=150)
plt.close()

print("\nΟλοκληρώθηκε! Όλα τα διαγράμματα αποθηκεύτηκαν επιτυχώς.")
