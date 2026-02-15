package org.example.kurskino.DB;

import eu.hansolo.tilesfx.events.BoundsEventListener;

import java.sql.*;

public class UsersDB {
    //private final String HOST = "10.207.144.159";
    private final String HOST = "127.0.0.1";
    private final String PORT = "3306";
    private final String DB_NAME = "user009_db1";
    private final String LOGIN = "user009_user1"; // Если OpenServer, то здесь mysql напишите
    private final String PASS = "m_ayae9U"; // Если OpenServer, то здесь mysql напишите

    private Connection dbConn = null;

    private Connection getDbConnection() throws ClassNotFoundException, SQLException {
        String connStr = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME + "?characterEncoding=UTF8";
        Class.forName("com.mysql.cj.jdbc.Driver");
        dbConn = DriverManager.getConnection(connStr, LOGIN, PASS);
        return dbConn;
    }

    public Integer checkLogin(String log,String pas) throws SQLException, ClassNotFoundException {
        String sql = "SELECT idUser FROM user WHERE login = ? AND password = ?";

        PreparedStatement prStInsert = getDbConnection().prepareStatement(sql);
        prStInsert.setString(1, log);
        prStInsert.setString(2, pas);
        ResultSet res = prStInsert.executeQuery();

        while (res.next())
            return res.getInt("idUser");
        return 0;
    }

    public boolean checkLogin(String log) throws SQLException, ClassNotFoundException {
        String sql = "SELECT idUser FROM user WHERE login = ?";

        PreparedStatement prStInsert = getDbConnection().prepareStatement(sql);
        prStInsert.setString(1, log);
        ResultSet res = prStInsert.executeQuery();

        while (res.next())
            return false;
        return true;
    }


    public Integer getIdRole(Integer id) throws SQLException, ClassNotFoundException {
        String sql = "SELECT role_idRole FROM user WHERE idUser = ?";

        PreparedStatement prStInsert = getDbConnection().prepareStatement(sql);
        prStInsert.setInt(1, id);
        ResultSet res = prStInsert.executeQuery();

        while (res.next())
            return res.getInt("role_idRole");
        return 1;
    }

    public Integer gerIdUser(String log) throws SQLException, ClassNotFoundException {
        String sql = "SELECT idUser FROM user WHERE login = ?";

        PreparedStatement prStInsert = getDbConnection().prepareStatement(sql);
        prStInsert.setString(1, log);
        ResultSet res = prStInsert.executeQuery();

        while (res.next())
            return res.getInt("idUser");
        return 0;
    }

    public void setUser(String log, String pas) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO user (login, password, role_idRole) VALUES (?,?,1)";

        PreparedStatement prSt = getDbConnection().prepareStatement(sql);
        prSt.setString(1, log);
        prSt.setString(2, pas);

        prSt.executeUpdate();
    }



}
