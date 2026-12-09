package com.logicore.db;

import com.logicore.model.Customer;
import com.logicore.model.LDepositor;
import com.logicore.model.LEmployee;
import com.logicore.model.LItem;
import com.logicore.model.LLocation;
import com.logicore.model.LOrder;
import com.logicore.model.LReceipt;
import com.logicore.model.User;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class LogicoreDatabase implements AutoCloseable {
    private final Connection connection;

    public LogicoreDatabase(String host, int port, String database,
                            String username, String password) throws SQLException {
        String url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC";
        connection = DriverManager.getConnection(url, username, password);
        connection.setAutoCommit(false);
    }

    public void save(LItem item, LOrder order, LReceipt receipt) throws SQLException {
        try {
            if (item != null) {
                String itemSql = "INSERT INTO l_items "
                        + "(item_SSCC, item_PackType_Code, item_loc_id, item_dpt_id) "
                        + "VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = connection.prepareStatement(itemSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, item.getItemSscc());
                    ps.setString(2, item.getItemPackTypeCode());
                    ps.setInt(3, item.getItemLocId());
                    ps.setInt(4, item.getItemDptId());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            item.setItemId(keys.getInt(1));
                        }
                    }
                }
            }

            insertOrder(order);

            if (receipt != null) {
                executeUpdate(
                        "INSERT INTO l_receipts "
                                + "(rct_id, rct_code, rct_input_date, rct_quantity, rct_status_Id, "
                                + "rct_Item_id, rct_truck_id, rct_loc_id, rct_emp_id) "
                                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        receipt.getRctId() == 0 ? null : receipt.getRctId(),
                        receipt.getRctCode(), receipt.getRctInputDate(),
                        receipt.getRctQuantity(), receipt.getRctStatusId(), receipt.getRctItemId(),
                        receipt.getRctTruckId(), receipt.getRctLocId(), receipt.getRctEmpId());
            }

            connection.commit();
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        }
    }

    /** Βρίσκει θέση αποθήκης με βάση το loc_code και φέρνει το loc_id και το L_Led. */
    public LLocation findLocationByCode(String locCode) throws SQLException {
        String sql = "SELECT loc_id, loc_code, loc_unit_type, loc_type, L_Led FROM l_location WHERE loc_code = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, locCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LLocation loc = new LLocation();
                    loc.setLocId(rs.getInt("loc_id"));
                    loc.setLocCode(rs.getString("loc_code"));
                    loc.setLocUnitType(rs.getString("loc_unit_type"));
                    loc.setLocType(rs.getString("loc_type"));
                    int led = rs.getInt("L_Led");
                    loc.setLLed(rs.wasNull() ? null : led);
                    return loc;
                }
            }
        }
        return null;
    }

    /** Καλεί την Stored Procedure ElegxosStock για να ενημερώσει το L_Led (0 ή 1). */
    public void callElegxosStock(int locId, String packType) throws SQLException {
        String sql = "{CALL ElegxosStock(?, ?)}";
        try (CallableStatement stmt = connection.prepareCall(sql)) {
            stmt.setInt(1, locId);
            stmt.setString(2, packType);
            stmt.execute();
            connection.commit();
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        }
    }


    /** Φέρνει όλους τους αποθέτες από l_depositors (συμψηφισμός με Customer). */
    public List<LDepositor> getAllDepositors() throws SQLException {
        List<LDepositor> list = new ArrayList<>();
        String sql = "SELECT dpt_id, dpt_code FROM l_depositors ORDER BY dpt_id";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new LDepositor(
                        rs.getInt("dpt_id"),
                        rs.getString("dpt_code")
                ));
            }
        }
        return list;
    }

    /** Βοηθητική μετατροπή User -> LEmployee. */
    public LEmployee resolveEmployee(User user) {
        return LEmployee.fromUser(user);
    }

    /** Βοηθητική μετατροπή Customer -> LDepositor. */
    public LDepositor resolveDepositor(Customer customer) {
        return LDepositor.fromCustomer(customer);
    }

    private void insertOrder(LOrder order) throws SQLException {
        if (order == null) {
            return;
        }

        String sql = "INSERT INTO l_orders "
                + "(ord_id, ord_code, ord_output_date, ord_quantity, ord_status_id, "
                + "ord_Item_id, ord_truck_id, ord_loc_id, ord_emp_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            if (order.getOrdId() == 0) {
                statement.setNull(1, Types.INTEGER);
            } else {
                statement.setInt(1, order.getOrdId());
            }
            statement.setObject(2, order.getOrdCode());
            statement.setObject(3, order.getOrdOutputDate());
            statement.setObject(4, order.getOrdQuantity());
            statement.setObject(5, order.getOrdStatusId());
            statement.setObject(6, order.getOrdItemId());
            statement.setObject(7, order.getOrdTruckId());
            statement.setObject(8, order.getOrdLocId());
            statement.setObject(9, order.getOrdEmpId());
            statement.executeUpdate();
        }
    }

    private void executeUpdate(String sql, Object... values) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                if (values[i] == null) {
                    statement.setNull(i + 1, Types.NULL);
                } else {
                    statement.setObject(i + 1, values[i]);
                }
            }
            statement.executeUpdate();
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}