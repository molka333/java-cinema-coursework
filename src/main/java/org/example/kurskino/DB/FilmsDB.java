package org.example.kurskino.DB;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.example.kurskino.models.CinemaSeans;
import org.example.kurskino.models.Films;

import java.sql.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class FilmsDB {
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

    public ArrayList<Films> getFilms() throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM cinema";

        Statement statement = getDbConnection().createStatement();
        ResultSet res = statement.executeQuery(sql);

        ArrayList<Films> FilmsList = new ArrayList<Films>();

        while (res.next()) {
             Integer id = res.getInt("idCinema");
             String name = res.getString("name");
             String genre = res.getString("genre");
             String country = res.getString("country");
             Time time = res.getTime("time");
             String info = res.getString("info");
             Image image = new Image(res.getString("image"));
             ImageView imageView = new ImageView(image);
             imageView.setFitHeight(300);
             imageView.setPreserveRatio(true);
             String URL = res.getString("URL");

            Films film = new Films(id, name,  genre,  country,  time, info,  imageView,  URL);
            FilmsList.add(film);
        }
        return FilmsList;
    }

    public ArrayList<CinemaSeans> getDateSeans(Integer id) throws SQLException, ClassNotFoundException {

        String sql = "SELECT * FROM cinemaseans as c, zal_has_cinemaseans as z WHERE c.cinema_idCinema = ? and c.idCinemaSeans = z.cinemaSeans_idCinemaSeans ORDER BY c.data ASC";

        PreparedStatement prStInsert = getDbConnection().prepareStatement(sql);
        prStInsert.setInt(1, id);
        ResultSet res = prStInsert.executeQuery();


        ArrayList<CinemaSeans> CinemaSeansList = new ArrayList<CinemaSeans>();

        while (res.next()) {
            Integer idSeans = res.getInt("idCinemaSeans");
            Timestamp date = res.getTimestamp("data");
            Integer zal = res.getInt("zal_idZal");
            Integer price = res.getInt("price");

            LocalDateTime dbDateTime = date.toLocalDateTime();
            LocalDateTime currentDateTime = LocalDateTime.now().plusMinutes(10);
            if (dbDateTime.isAfter(currentDateTime)) {
                CinemaSeans film = new CinemaSeans(idSeans,date,zal,price);
                CinemaSeansList.add(film);
            }

        }
        return CinemaSeansList;
    }

    public ArrayList<Integer> getAllKinoteatr() throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM kinoteatr";

        Statement statement = getDbConnection().createStatement();
        ResultSet res = statement.executeQuery(sql);

        ArrayList<Integer> kinoteatrList = new ArrayList<Integer>();

        while (res.next()){
            kinoteatrList.add(res.getInt("idKinoteatr"));
        }

        return kinoteatrList;
    }

    public String getKinoteatrAddress(Integer id) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM kinoteatr WHERE idKinoteatr = ?";

        PreparedStatement prStInsert = getDbConnection().prepareStatement(sql);
        prStInsert.setInt(1, id);
        ResultSet res = prStInsert.executeQuery();

        if (res.next()){
            return res.getString("address");
        }
        return "not address";
    }

    public Integer getKinoteatr(Integer idZal) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM zal WHERE idZal = ?";

        PreparedStatement prStInsert = getDbConnection().prepareStatement(sql);
        prStInsert.setInt(1, idZal);
        ResultSet res = prStInsert.executeQuery();

        if (res.next()){
            return res.getInt("kinoteatr_idKinoteatr");
        }

        return 0;
    }

    public boolean[][] getRow(Integer idZal) throws SQLException, ClassNotFoundException {
        String sqlMax = "SELECT MAX(row_number) as row, MAX(seat_number) as seat FROM `seat` WHERE zal_idZal = ?";

        PreparedStatement statementMax = getDbConnection().prepareStatement(sqlMax);
        statementMax.setInt(1, idZal);
        ResultSet resMax = statementMax.executeQuery();


        // Проверьте, есть ли строки для maxRow и maxSeat
        if (!resMax.next()) {
            statementMax.close();
            return new boolean[0][0]; // или обработка другого рода, если данные отсутствуют
        }

        Integer maxRow = resMax.getInt("row");
        Integer maxSeat = resMax.getInt("seat");


        String sql = "SELECT row_number, COUNT(seat_number) as count FROM `seat` WHERE zal_idZal = ? GROUP BY row_number";

        PreparedStatement prStInsert = getDbConnection().prepareStatement(sql);
        prStInsert.setInt(1, idZal);
        ResultSet res = prStInsert.executeQuery();

        boolean[][] zalBooleanSeat = new boolean[maxRow][maxSeat];
        for (int i = 0; i < zalBooleanSeat.length; i++) {
            Arrays.fill(zalBooleanSeat[i], false);
        }

        while(res.next()){

            int row = res.getInt("row_number") - 1;
            int count = res.getInt("count");

            for (int seat = ((maxSeat - count) / 2); seat < (count + ((maxSeat - count) / 2)); seat++) {
                zalBooleanSeat[row][seat] = true; // Учти нумерацию с нуля
            }
        }
        return zalBooleanSeat;
    }

    public boolean[][] getDizable(Integer idCinemaSeans,boolean[][] dezableSeat) throws SQLException, ClassNotFoundException {
        String sql = "SELECT s.row_number, s.seat_number FROM bookedseats bs " +
                "JOIN seat s ON bs.seat_idSeat = s.idSeat " +
                "JOIN orders o ON bs.orders_idOrders = o.idOrders " +
                "JOIN zal_has_cinemaseans zh ON o.zal_has_cinemaseans_cinemaSeans_idCinemaSeans = zh.cinemaSeans_idCinemaSeans " +
                "WHERE zh.cinemaSeans_idCinemaSeans = ?";


        PreparedStatement prStInsert = getDbConnection().prepareStatement(sql);
        prStInsert.setInt(1, idCinemaSeans);
        ResultSet res = prStInsert.executeQuery();

        for (int i = 0; i < dezableSeat.length; i++) {
            Arrays.fill(dezableSeat[i], false);
        }

        while (res.next()){
            int row = res.getInt("row_number") - 1;
            int count = res.getInt("seat_number") - 1;
            dezableSeat[row][count] = true;
        }
        return dezableSeat;
    }

    public Integer setOrders(Integer idCinemaSeans,Integer idZal,Integer idUser) throws SQLException, ClassNotFoundException {
        // SQL-запрос для выбора существующих заказов
        String sqlSelect = "SELECT idOrders FROM orders " +
                "WHERE zal_has_cinemaseans_cinemaSeans_idCinemaSeans = ?" +
                "  AND zal_has_cinemaseans_zal_idZal = ?"+
                "  AND user_idUser = ?";



        PreparedStatement prStInsert1 = getDbConnection().prepareStatement(sqlSelect);
        prStInsert1.setInt(1, idCinemaSeans);
        prStInsert1.setInt(2, idZal);
        prStInsert1.setInt(3, idUser);
        ResultSet res = prStInsert1.executeQuery();
        if (res.next()){
            return res.getInt("idOrders");
        }else {
            String sqlInsert = "INSERT INTO orders (zal_has_cinemaseans_cinemaSeans_idCinemaSeans, zal_has_cinemaseans_zal_idZal, user_idUser) VALUES (?,?,?)";

            PreparedStatement prStInsert = getDbConnection().prepareStatement(sqlInsert);
            prStInsert.setInt(1, idCinemaSeans);
            prStInsert.setInt(2, idZal);
            prStInsert.setInt(3, idUser);

            prStInsert.executeUpdate();
        }
        return setOrders(idCinemaSeans, idZal, idUser);

    }

    public void setBookedSeat(Integer idOrders,Integer row, Integer seat,Integer idZal) throws SQLException, ClassNotFoundException {
        Integer idSeat = getIdSeat(row,seat,idZal);
        String sql = "INSERT INTO bookedseats (orders_idOrders, seat_idSeat) VALUES (?,?)";

        PreparedStatement prSt = getDbConnection().prepareStatement(sql);
        prSt.setInt(1, idOrders);
        prSt.setInt(2, idSeat);

        prSt.executeUpdate();
    }

    public Integer getIdSeat(Integer row, Integer seat, Integer idZal) throws SQLException, ClassNotFoundException {
        String sql = "SELECT idSeat FROM seat WHERE " +
                "zal_idZal = ? " +
                "AND row_number = ? " +
                "AND seat_number = ?;";

        try (PreparedStatement prSt = getDbConnection().prepareStatement(sql)) {
            prSt.setInt(1, idZal);
            prSt.setInt(2, row);
            prSt.setInt(3, seat);

            ResultSet res = prSt.executeQuery(); // Вызываем executeQuery без аргументов

            if (res.next()) {
                return res.getInt("idSeat"); // Возвращаем idSeat, если найдено
            }
        }

        return null; // Возвращаем null, если не найдено
    }

    public void deleteFilm(Integer id) throws SQLException, ClassNotFoundException {
        String sql = "DELETE FROM cinema WHERE idCinema = " + id;
        PreparedStatement prSt = getDbConnection().prepareStatement(sql);
        prSt.executeUpdate();
    }

    public void setFilm(String name, String genre, String country, Time time, String info, String Image, String URL) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO cinema (name, genre, country, time, info, Image, URL) VALUES (?,?,?,?,?,?,?)";

        PreparedStatement prSt = getDbConnection().prepareStatement(sql);
        prSt.setString(1, name);
        prSt.setString(2, genre);
        prSt.setString(3, country);
        prSt.setTime(4, time);
        prSt.setString(5, info);
        prSt.setString(6, Image);
        prSt.setString(7, URL);

        prSt.executeUpdate();
        }

    public void updateFilm(String name, String genre, String country, Time time, String info, String Image, String URL,Integer idCinema) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE cinema SET name = ?, genre = ?, country = ?, time = ?, info = ?, Image = ?, URL = ? WHERE idCinema = ?";

        PreparedStatement prSt = getDbConnection().prepareStatement(sql);
        prSt.setString(1, name);
        prSt.setString(2, genre);
        prSt.setString(3, country);
        prSt.setTime(4, time);
        prSt.setString(5, info);
        prSt.setString(6, Image);
        prSt.setString(7, URL);
        prSt.setInt(8, idCinema);

        prSt.executeUpdate();
    }


    public Map<Integer, ArrayList<List<Integer>>> getMapZal() throws SQLException, ClassNotFoundException {
        Map<Integer, ArrayList<List<Integer>>> mapZal = new HashMap<>();
        ArrayList<Integer> keyList = getAllKinoteatr();
        for (Integer key : keyList){
            ArrayList<List<Integer>> zalList = getZal(key);
            mapZal.put(key, zalList);
        }
        return mapZal;
    }
    public ArrayList<List<Integer>> getZal(Integer id) throws SQLException, ClassNotFoundException {
        String sql = "SELECT idZal, number from zal WHERE kinoteatr_idKinoteatr = ?";

        PreparedStatement prStInsert = getDbConnection().prepareStatement(sql);
        prStInsert.setInt(1, id);
        ResultSet res = prStInsert.executeQuery();

        ArrayList<List<Integer>> zalList = new ArrayList<>();
        while (res.next()) {
            zalList.add(Arrays.asList(res.getInt("idZal"), res.getInt("number")));
        }
        return zalList;
    }

    public ArrayList<CinemaSeans> getSelectDateSeans(String selectDate, Integer idZal) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM cinemaseans AS c, zal_has_cinemaseans AS z, cinema AS cin " +
                "WHERE z.zal_idZal = ? AND c.idCinemaSeans = z.cinemaSeans_idCinemaSeans AND cin.idCinema = c.cinema_idCinema";

        ArrayList<CinemaSeans> CinemaSeansList = new ArrayList<>();

        try (Connection conn = getDbConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setInt(1, idZal); // Установка параметра ID зала

            ResultSet res = statement.executeQuery();

            while (res.next()) {
                String timeString = res.getString("time");
                Timestamp dataTimeString = res.getTimestamp("data");
                Integer idSeans = res.getInt("idCinemaSeans");
                Integer idCinema = res.getInt("cinema_idCinema");

                LocalDateTime dbDateTime = dataTimeString.toLocalDateTime();

                // Округляем dbTimeDate вниз до ближайшего получаса
                LocalTime roundStartTime = LocalTime.of(dbDateTime.getHour(), (dbDateTime.getMinute() / 30) * 30);

                // Разбираем строку в LocalTime
                LocalTime dbTime = LocalTime.parse(timeString, DateTimeFormatter.ofPattern("HH:mm:ss"));

                // Добавляем часы и минуты к currentDateTime
                LocalDateTime endDateTime = dbDateTime
                        .plusHours(dbTime.getHour())
                        .plusMinutes(dbTime.getMinute() + 10);

                long minutesDifference = java.time.Duration.between(roundStartTime, endDateTime).toMinutes();

                // Переводим разницу в получасы
                Integer halfHoursCount = (int) (minutesDifference / 30);

                CinemaSeans cinemaSeans = new CinemaSeans(idSeans, idZal, getNameFilm(idCinema),idCinema, dbDateTime, halfHoursCount);
                CinemaSeansList.add(cinemaSeans);
            }
        }
        return CinemaSeansList;
    }


    public String getNameFilm(Integer id){
        String sql = "SELECT * FROM cinema WHERE idCinema = ?";
        try (Connection conn = getDbConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setInt(1, id); // Установка параметра ID зала
                ResultSet res = statement.executeQuery();
                if (res.next()){
                return res.getString("name");}
            } catch (SQLException e) {
            throw new RuntimeException(e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        return "Nan";
    }

    public void addSeans(LocalTime newStartTime, int cinemaId, LocalDate formattedDate, int idZal, int price) throws SQLException, ClassNotFoundException {
        String sqlSeans = "INSERT INTO `cinemaseans` (`cinema_idCinema`, `data`, `price`) VALUES (?, ?, ?);";
        String sqlZalHasSeans = "INSERT INTO `zal_has_cinemaseans` (`zal_idZal`, `cinemaSeans_idCinemaSeans`) VALUES (?, LAST_INSERT_ID());"; // Используем LAST_INSERT_ID для получения последнего ID

        try (Connection conn = getDbConnection();
             PreparedStatement statementSeans = conn.prepareStatement(sqlSeans, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement statementZalHasSeans = conn.prepareStatement(sqlZalHasSeans)) {

            // Правильный DateTimeFormatter для строки "15:11:2024 20:00:00"
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd:MM:yyyy HH:mm:ss");

            // Парсим строку
            LocalDateTime dateTime = LocalDateTime.parse(formattedDate.format(DateTimeFormatter.ofPattern("dd:MM:yyyy")) + " " + newStartTime.format(DateTimeFormatter.ofPattern("HH:mm:ss")), dateFormatter);

            // Создаем Timestamp
            Timestamp timestamp = Timestamp.valueOf(dateTime);

            // Заполнение первого запроса
            statementSeans.setInt(1, cinemaId);
            statementSeans.setTimestamp(2, timestamp);
            statementSeans.setInt(3, price);


            // Выполнение первого запроса
            int rowsAffectedSeans = statementSeans.executeUpdate(); // Выполнение добавления

            if (rowsAffectedSeans > 0) {
                // Получаем ID добавленного сеанса для второго запроса
                ResultSet generatedKeys = statementSeans.getGeneratedKeys();
                if (generatedKeys.next()) {
                    generatedKeys.getInt(1); // Получаем сгенерированный ID

                    // Заполнение второго запроса
                    statementZalHasSeans.setInt(1, idZal);

                    // Выполнение второго запроса
                    statementZalHasSeans.executeUpdate(); // Добавление связи
                }
            }
        }
    }


    public ArrayList<Integer> getAllZal() throws SQLException, ClassNotFoundException {
        String sql = "SELECT * from zal";

        Statement statement = getDbConnection().createStatement();
        ResultSet res = statement.executeQuery(sql);

        ArrayList<Integer> zalList = new ArrayList<>();
        while (res.next()) {
            zalList.add(res.getInt("idZal"));
        }
        return zalList;
    }
}
