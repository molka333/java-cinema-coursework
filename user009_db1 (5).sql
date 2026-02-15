-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Хост: 127.0.0.1
-- Время создания: Ноя 27 2024 г., 19:46
-- Версия сервера: 10.4.28-MariaDB
-- Версия PHP: 8.2.4

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- База данных: `user009_db1`
--

-- --------------------------------------------------------

--
-- Структура таблицы `bookedseats`
--

CREATE TABLE `bookedseats` (
  `idBookedSeats` int(11) NOT NULL,
  `orders_idOrders` int(11) NOT NULL,
  `seat_idSeat` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `bookedseats`
--

INSERT INTO `bookedseats` (`idBookedSeats`, `orders_idOrders`, `seat_idSeat`) VALUES
(11, 7, 376),
(12, 7, 377),
(13, 7, 378),
(14, 7, 379),
(15, 7, 380),
(16, 7, 381),
(17, 8, 382),
(18, 8, 383),
(19, 9, 376),
(20, 9, 377),
(21, 9, 378),
(22, 9, 379);

-- --------------------------------------------------------

--
-- Структура таблицы `cinema`
--

CREATE TABLE `cinema` (
  `idCinema` int(11) NOT NULL,
  `name` varchar(45) DEFAULT NULL,
  `genre` varchar(100) NOT NULL,
  `country` varchar(100) NOT NULL,
  `time` time NOT NULL,
  `info` text NOT NULL,
  `Image` varchar(300) NOT NULL,
  `URL` varchar(300) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `cinema`
--

INSERT INTO `cinema` (`idCinema`, `name`, `genre`, `country`, `time`, `info`, `Image`, `URL`) VALUES
(1, 'Субстанция', 'США, Великобритания, Франция', 'драма, ужасы, мерзость', '02:24:00', 'Слава голливудской звезды Элизабет Спаркл осталась в прошлом, хоть она всё ещё ведёт популярное фитнес-шоу на телевидении. Когда её передачу собираются перезапустить с новой звездой, Элизабет решает принять уникальный препарат «Субстанция». Так на свет появляется молодая и сексуальная Сью. Однако у совершенства есть своя цена, и расплата не заставит себя долго ждать.', 'https://avatars.mds.yandex.net/get-entity_search/2037212/954881082/S600xU_2x', 'https://vk.com/video_ext.php?oid=-2921881&id=ext.php?oid=-2921881'),
(2, 'Титаник', 'драма, романтика', 'США', '03:14:00', 'В фильме рассказывается история любви между Розой и Джеком, которые встречаются на борту мечты, Титаника, и были разлучены трагедией.', 'https://avatars.mds.yandex.net/get-ott/2419418/2a00000178db661f735e8c376668da7f5993/orig', 'https://vk.com/video_ext.php?oid=-29218811&id=456244148'),
(4, 'Звёздные войны: Эпизод V', 'фантастика, приключения', 'США', '02:04:00', 'Сопротивление продолжает борьбу с Империей, а Люк Скайуокер обучается искусству использования Силы.', 'https://avatars.mds.yandex.net/get-ott/2419418/2a00000183cd112865421059c3f8a4d55800/orig', 'https://vk.com/video_ext.php?oid=-222167977&id=4562399&id=ext.php?oid=-2221679'),
(32, 'Живая сталь', 'фантастика, боевик, семейный', 'США, Индия', '02:07:00', 'События фильма происходят в будущем, где бокс запрещен за негуманностью и заменен боями 2000-фунтовых роботов, управляемых людьми. Бывший боксер, а теперь промоутер, переметнувшийся в Робобокс, решает, что наконец нашел своего чемпиона, когда ему попадается выбракованный, но очень способный робот. Одновременно на жизненном пути героя возникает 11-летний парень, оказывающийся его сыном. И по мере того, как машина пробивает свой путь к вершине, обретшие друг друга отец и сын учатся дружить.', 'https://avatars.mds.yandex.net/get-kinopoisk-image/1600647/a2da53fd-24c9-4715-8f98-5382b387fd4d/300x450', 'https://vk.com/video_ext.php?oid=-13981689&id=161104474');

--
-- Триггеры `cinema`
--
DELIMITER $$
CREATE TRIGGER `before_insert_video` BEFORE INSERT ON `cinema` FOR EACH ROW BEGIN
    DECLARE new_url VARCHAR(255);
    DECLARE video_id VARCHAR(20);
    DECLARE owner_id VARCHAR(20);

    -- Извлекаем video_id и owner_id из исходной ссылки
    SET video_id = SUBSTRING_INDEX(SUBSTRING_INDEX(NEW.URL, '_', -1), '_', -1);
    SET owner_id = SUBSTRING_INDEX(SUBSTRING_INDEX(NEW.URL, '-', -1), '_', 1);

    -- Формируем новую ссылку
    SET new_url = CONCAT('https://vk.com/video_ext.php?oid=-', owner_id, '&id=', video_id);

    -- Устанавливаем новое значение в колонку video_url
    SET NEW.URL = new_url;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `before_update_video` BEFORE UPDATE ON `cinema` FOR EACH ROW BEGIN
    DECLARE new_url VARCHAR(255);
    DECLARE video_id VARCHAR(20);
    DECLARE owner_id VARCHAR(20);

    -- Извлекаем video_id и owner_id из исходной ссылки
    SET video_id = SUBSTRING_INDEX(SUBSTRING_INDEX(NEW.URL, '_', -1), '_', -1);
    SET owner_id = SUBSTRING_INDEX(SUBSTRING_INDEX(NEW.URL, '-', -1), '_', 1);

    -- Формируем новую ссылку
    SET new_url = CONCAT('https://vk.com/video_ext.php?oid=-', owner_id, '&id=', video_id);

    -- Устанавливаем новое значение в колонку video_url
    SET NEW.URL = new_url;
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Структура таблицы `cinemaseans`
--

CREATE TABLE `cinemaseans` (
  `idCinemaSeans` int(11) NOT NULL,
  `cinema_idCinema` int(11) NOT NULL,
  `data` datetime DEFAULT NULL,
  `price` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `cinemaseans`
--

INSERT INTO `cinemaseans` (`idCinemaSeans`, `cinema_idCinema`, `data`, `price`) VALUES
(1, 1, '2024-11-25 16:00:00', 500),
(2, 1, '2024-11-20 19:00:00', 500),
(5, 1, '2024-11-22 16:00:00', 500),
(6, 1, '2024-11-21 16:00:00', 550),
(7, 2, '2024-11-14 16:00:00', 700),
(9, 2, '2024-11-18 13:00:00', 150),
(10, 1, '2024-11-17 23:00:00', 111),
(11, 1, '2024-11-22 12:10:00', 4444),
(12, 1, '2024-11-27 13:00:00', 300);

--
-- Триггеры `cinemaseans`
--
DELIMITER $$
CREATE TRIGGER `before_insert_seans` BEFORE INSERT ON `cinemaseans` FOR EACH ROW BEGIN
    IF NEW.data < CURDATE() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Дата не может быть в прошлом';
    END IF;
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Структура таблицы `kinoteatr`
--

CREATE TABLE `kinoteatr` (
  `idKinoteatr` int(11) NOT NULL,
  `address` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `kinoteatr`
--

INSERT INTO `kinoteatr` (`idKinoteatr`, `address`) VALUES
(1, 'небо'),
(2, 'фантастика');

-- --------------------------------------------------------

--
-- Структура таблицы `orders`
--

CREATE TABLE `orders` (
  `idOrders` int(11) NOT NULL,
  `zal_has_cinemaseans_cinemaSeans_idCinemaSeans` int(11) NOT NULL,
  `zal_has_cinemaseans_zal_idZal` int(11) NOT NULL,
  `user_idUser` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `orders`
--

INSERT INTO `orders` (`idOrders`, `zal_has_cinemaseans_cinemaSeans_idCinemaSeans`, `zal_has_cinemaseans_zal_idZal`, `user_idUser`) VALUES
(7, 1, 1, 8),
(8, 2, 1, 8),
(9, 12, 1, 9);

-- --------------------------------------------------------

--
-- Структура таблицы `role`
--

CREATE TABLE `role` (
  `idRole` int(11) NOT NULL,
  `name` varchar(45) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `role`
--

INSERT INTO `role` (`idRole`, `name`) VALUES
(1, 'user'),
(2, 'admin');

-- --------------------------------------------------------

--
-- Структура таблицы `seat`
--

CREATE TABLE `seat` (
  `idSeat` int(11) NOT NULL,
  `zal_idZal` int(11) NOT NULL,
  `row_number` int(11) NOT NULL,
  `seat_number` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `seat`
--

INSERT INTO `seat` (`idSeat`, `zal_idZal`, `row_number`, `seat_number`) VALUES
(324, 1, 1, 1),
(325, 1, 1, 2),
(326, 1, 1, 3),
(327, 1, 1, 4),
(328, 1, 1, 5),
(329, 1, 1, 6),
(330, 1, 1, 7),
(331, 1, 1, 8),
(332, 1, 1, 9),
(333, 1, 1, 10),
(334, 1, 2, 1),
(335, 1, 2, 2),
(336, 1, 2, 3),
(337, 1, 2, 4),
(338, 1, 2, 5),
(339, 1, 2, 6),
(340, 1, 2, 7),
(341, 1, 2, 8),
(342, 1, 2, 9),
(343, 1, 2, 10),
(344, 1, 3, 1),
(345, 1, 3, 2),
(346, 1, 3, 3),
(347, 1, 3, 4),
(348, 1, 3, 5),
(349, 1, 3, 6),
(350, 1, 3, 7),
(351, 1, 3, 8),
(352, 1, 3, 9),
(353, 1, 3, 10),
(354, 1, 4, 1),
(355, 1, 4, 2),
(356, 1, 4, 3),
(357, 1, 4, 4),
(358, 1, 4, 5),
(359, 1, 4, 6),
(360, 1, 4, 7),
(361, 1, 4, 8),
(362, 1, 4, 9),
(363, 1, 4, 10),
(364, 1, 5, 1),
(365, 1, 5, 2),
(366, 1, 5, 3),
(367, 1, 5, 4),
(368, 1, 5, 5),
(369, 1, 5, 6),
(370, 1, 5, 7),
(371, 1, 5, 8),
(372, 1, 5, 9),
(373, 1, 5, 10),
(374, 1, 5, 11),
(375, 1, 5, 12),
(376, 1, 6, 1),
(377, 1, 6, 2),
(378, 1, 6, 3),
(379, 1, 6, 4),
(380, 1, 6, 5),
(381, 1, 6, 6),
(382, 1, 6, 7),
(383, 1, 6, 8),
(384, 1, 6, 9),
(385, 1, 6, 10),
(386, 1, 6, 11),
(387, 1, 6, 12),
(388, 2, 1, 1),
(389, 2, 1, 2),
(390, 2, 1, 3),
(391, 2, 1, 4),
(392, 2, 1, 5),
(393, 2, 1, 6),
(394, 2, 1, 7),
(395, 2, 1, 8),
(396, 2, 1, 9),
(397, 2, 1, 10),
(398, 2, 2, 1),
(399, 2, 2, 2),
(400, 2, 2, 3),
(401, 2, 2, 4),
(402, 2, 2, 5),
(403, 2, 2, 6),
(404, 2, 2, 7),
(405, 2, 2, 8),
(406, 2, 2, 9),
(407, 2, 2, 10),
(408, 2, 3, 1),
(409, 2, 3, 2),
(410, 2, 3, 3),
(411, 2, 3, 4),
(412, 2, 3, 5),
(413, 2, 3, 6),
(414, 2, 3, 7),
(415, 2, 3, 8),
(416, 2, 3, 9),
(417, 2, 3, 10),
(418, 2, 4, 1),
(419, 2, 4, 2),
(420, 2, 4, 3),
(421, 2, 4, 4),
(422, 2, 4, 5),
(423, 2, 4, 6),
(424, 2, 4, 7),
(425, 2, 4, 8),
(426, 2, 4, 9),
(427, 2, 4, 10),
(428, 4, 1, 1),
(429, 4, 1, 2),
(430, 4, 1, 3),
(431, 4, 1, 4),
(432, 4, 1, 5),
(433, 4, 1, 6),
(434, 4, 1, 7),
(435, 4, 1, 8),
(436, 4, 1, 9),
(437, 4, 1, 10),
(438, 4, 2, 1),
(439, 4, 2, 2),
(440, 4, 2, 3),
(441, 4, 2, 4),
(442, 4, 2, 5),
(443, 4, 2, 6),
(444, 4, 2, 7),
(445, 4, 2, 8),
(446, 4, 2, 9),
(447, 4, 2, 10),
(448, 4, 3, 1),
(449, 4, 3, 2),
(450, 4, 3, 3),
(451, 4, 3, 4),
(452, 4, 3, 5),
(453, 4, 3, 6),
(454, 4, 3, 7),
(455, 4, 3, 8),
(456, 4, 3, 9),
(457, 4, 3, 10),
(458, 4, 4, 1),
(459, 4, 4, 2),
(460, 4, 4, 3),
(461, 4, 4, 4),
(462, 4, 4, 5),
(463, 4, 4, 6),
(464, 4, 4, 7),
(465, 4, 4, 8),
(466, 4, 4, 9),
(467, 4, 4, 10),
(468, 3, 1, 1),
(469, 3, 1, 2),
(470, 3, 1, 3),
(471, 3, 1, 4),
(472, 3, 1, 5),
(473, 3, 1, 6),
(474, 3, 1, 7),
(475, 3, 1, 8),
(476, 3, 2, 1),
(477, 3, 3, 1),
(478, 3, 4, 1),
(479, 3, 2, 2),
(480, 3, 3, 2),
(481, 3, 4, 2),
(482, 3, 2, 3),
(483, 3, 3, 3),
(484, 3, 4, 3),
(485, 3, 2, 4),
(486, 3, 3, 4),
(487, 3, 4, 4),
(488, 3, 2, 5),
(489, 3, 3, 5),
(490, 3, 4, 5),
(491, 3, 2, 6),
(492, 3, 3, 6),
(493, 3, 4, 6),
(494, 3, 2, 7),
(495, 3, 3, 7),
(496, 3, 4, 7),
(497, 3, 2, 8),
(498, 3, 3, 8),
(499, 3, 4, 8),
(500, 3, 2, 9),
(501, 3, 3, 9),
(502, 3, 4, 9),
(503, 3, 2, 10),
(504, 3, 3, 10),
(505, 3, 4, 10),
(507, 5, 1, 1),
(508, 5, 1, 2),
(509, 5, 1, 3),
(510, 5, 1, 4),
(511, 5, 1, 5),
(512, 5, 1, 6),
(513, 5, 1, 7),
(514, 5, 1, 8),
(515, 5, 2, 1),
(516, 5, 3, 1),
(517, 5, 4, 1),
(518, 5, 2, 2),
(519, 5, 3, 2),
(520, 5, 4, 2),
(521, 5, 2, 3),
(522, 5, 3, 3),
(523, 5, 4, 3),
(524, 5, 2, 4),
(525, 5, 3, 4),
(526, 5, 4, 4),
(527, 5, 2, 5),
(528, 5, 3, 5),
(529, 5, 4, 5),
(530, 5, 2, 6),
(531, 5, 3, 6),
(532, 5, 4, 6),
(533, 5, 2, 7),
(534, 5, 3, 7),
(535, 5, 4, 7),
(536, 5, 2, 8),
(537, 5, 3, 8),
(538, 5, 4, 8),
(539, 5, 2, 9),
(540, 5, 3, 9),
(541, 5, 4, 9),
(542, 5, 2, 10),
(543, 5, 3, 10),
(544, 5, 4, 10);

-- --------------------------------------------------------

--
-- Структура таблицы `user`
--

CREATE TABLE `user` (
  `idUser` int(11) NOT NULL,
  `login` varchar(45) DEFAULT NULL,
  `password` varchar(45) DEFAULT NULL,
  `role_idRole` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `user`
--

INSERT INTO `user` (`idUser`, `login`, `password`, `role_idRole`) VALUES
(4, 'zxczx', 'zxc', 1),
(5, 'zxcccc', 'zxc', 1),
(6, 'cinov.nek@gmail.com', 'zxc', 1),
(7, 'pivandopala2045@mail.ru', 'zxc', 1),
(8, 'zxc', 'zxc', 2),
(9, '9616328839@mail.ru', '123', 1);

-- --------------------------------------------------------

--
-- Структура таблицы `zal`
--

CREATE TABLE `zal` (
  `idZal` int(11) NOT NULL,
  `kinoteatr_idKinoteatr` int(11) NOT NULL,
  `number` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `zal`
--

INSERT INTO `zal` (`idZal`, `kinoteatr_idKinoteatr`, `number`) VALUES
(1, 1, 1),
(2, 1, 2),
(3, 1, 3),
(4, 2, 1),
(5, 2, 2);

-- --------------------------------------------------------

--
-- Структура таблицы `zal_has_cinemaseans`
--

CREATE TABLE `zal_has_cinemaseans` (
  `cinemaSeans_idCinemaSeans` int(11) NOT NULL,
  `zal_idZal` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `zal_has_cinemaseans`
--

INSERT INTO `zal_has_cinemaseans` (`cinemaSeans_idCinemaSeans`, `zal_idZal`) VALUES
(1, 1),
(2, 1),
(7, 1),
(9, 1),
(10, 1),
(11, 1),
(12, 1),
(5, 2),
(6, 4);

--
-- Индексы сохранённых таблиц
--

--
-- Индексы таблицы `bookedseats`
--
ALTER TABLE `bookedseats`
  ADD PRIMARY KEY (`idBookedSeats`),
  ADD KEY `seat_idSeat` (`seat_idSeat`),
  ADD KEY `orders_idOrders` (`orders_idOrders`);

--
-- Индексы таблицы `cinema`
--
ALTER TABLE `cinema`
  ADD PRIMARY KEY (`idCinema`);

--
-- Индексы таблицы `cinemaseans`
--
ALTER TABLE `cinemaseans`
  ADD PRIMARY KEY (`idCinemaSeans`),
  ADD KEY `fk_cinemaSeans_cinema1_idx` (`cinema_idCinema`);

--
-- Индексы таблицы `kinoteatr`
--
ALTER TABLE `kinoteatr`
  ADD PRIMARY KEY (`idKinoteatr`);

--
-- Индексы таблицы `orders`
--
ALTER TABLE `orders`
  ADD PRIMARY KEY (`zal_has_cinemaseans_cinemaSeans_idCinemaSeans`,`zal_has_cinemaseans_zal_idZal`,`user_idUser`),
  ADD UNIQUE KEY `idOrders` (`idOrders`),
  ADD KEY `orders_ibfk_1` (`zal_has_cinemaseans_zal_idZal`),
  ADD KEY `user_idUser` (`user_idUser`);

--
-- Индексы таблицы `role`
--
ALTER TABLE `role`
  ADD PRIMARY KEY (`idRole`);

--
-- Индексы таблицы `seat`
--
ALTER TABLE `seat`
  ADD PRIMARY KEY (`idSeat`),
  ADD KEY `zal_idZal` (`zal_idZal`);

--
-- Индексы таблицы `user`
--
ALTER TABLE `user`
  ADD PRIMARY KEY (`idUser`),
  ADD KEY `fk_user_role1_idx` (`role_idRole`);

--
-- Индексы таблицы `zal`
--
ALTER TABLE `zal`
  ADD PRIMARY KEY (`idZal`),
  ADD KEY `fk_zal_kinoteatr1_idx` (`kinoteatr_idKinoteatr`);

--
-- Индексы таблицы `zal_has_cinemaseans`
--
ALTER TABLE `zal_has_cinemaseans`
  ADD PRIMARY KEY (`zal_idZal`,`cinemaSeans_idCinemaSeans`),
  ADD UNIQUE KEY `cinemaSeans_idCinemaSeans` (`cinemaSeans_idCinemaSeans`),
  ADD KEY `fk_zal_has_cinemaSeans_cinemaSeans1_idx` (`cinemaSeans_idCinemaSeans`),
  ADD KEY `fk_zal_has_cinemaSeans_zal1_idx` (`zal_idZal`);

--
-- AUTO_INCREMENT для сохранённых таблиц
--

--
-- AUTO_INCREMENT для таблицы `bookedseats`
--
ALTER TABLE `bookedseats`
  MODIFY `idBookedSeats` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=23;

--
-- AUTO_INCREMENT для таблицы `cinema`
--
ALTER TABLE `cinema`
  MODIFY `idCinema` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=33;

--
-- AUTO_INCREMENT для таблицы `cinemaseans`
--
ALTER TABLE `cinemaseans`
  MODIFY `idCinemaSeans` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT для таблицы `kinoteatr`
--
ALTER TABLE `kinoteatr`
  MODIFY `idKinoteatr` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT для таблицы `orders`
--
ALTER TABLE `orders`
  MODIFY `idOrders` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT для таблицы `role`
--
ALTER TABLE `role`
  MODIFY `idRole` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT для таблицы `seat`
--
ALTER TABLE `seat`
  MODIFY `idSeat` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=545;

--
-- AUTO_INCREMENT для таблицы `user`
--
ALTER TABLE `user`
  MODIFY `idUser` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT для таблицы `zal`
--
ALTER TABLE `zal`
  MODIFY `idZal` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- Ограничения внешнего ключа сохраненных таблиц
--

--
-- Ограничения внешнего ключа таблицы `bookedseats`
--
ALTER TABLE `bookedseats`
  ADD CONSTRAINT `bookedseats_ibfk_2` FOREIGN KEY (`seat_idSeat`) REFERENCES `seat` (`idSeat`),
  ADD CONSTRAINT `bookedseats_ibfk_3` FOREIGN KEY (`orders_idOrders`) REFERENCES `orders` (`idOrders`);

--
-- Ограничения внешнего ключа таблицы `cinemaseans`
--
ALTER TABLE `cinemaseans`
  ADD CONSTRAINT `fk_cinemaSeans_cinema1` FOREIGN KEY (`cinema_idCinema`) REFERENCES `cinema` (`idCinema`) ON DELETE CASCADE ON UPDATE NO ACTION;

--
-- Ограничения внешнего ключа таблицы `orders`
--
ALTER TABLE `orders`
  ADD CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`zal_has_cinemaseans_zal_idZal`) REFERENCES `zal_has_cinemaseans` (`zal_idZal`),
  ADD CONSTRAINT `orders_ibfk_2` FOREIGN KEY (`zal_has_cinemaseans_cinemaSeans_idCinemaSeans`) REFERENCES `zal_has_cinemaseans` (`cinemaSeans_idCinemaSeans`),
  ADD CONSTRAINT `orders_ibfk_3` FOREIGN KEY (`user_idUser`) REFERENCES `user` (`idUser`);

--
-- Ограничения внешнего ключа таблицы `seat`
--
ALTER TABLE `seat`
  ADD CONSTRAINT `seat_ibfk_1` FOREIGN KEY (`zal_idZal`) REFERENCES `zal` (`idZal`);

--
-- Ограничения внешнего ключа таблицы `user`
--
ALTER TABLE `user`
  ADD CONSTRAINT `fk_user_role1` FOREIGN KEY (`role_idRole`) REFERENCES `role` (`idRole`) ON DELETE NO ACTION ON UPDATE NO ACTION;

--
-- Ограничения внешнего ключа таблицы `zal`
--
ALTER TABLE `zal`
  ADD CONSTRAINT `fk_zal_kinoteatr1` FOREIGN KEY (`kinoteatr_idKinoteatr`) REFERENCES `kinoteatr` (`idKinoteatr`) ON DELETE NO ACTION ON UPDATE NO ACTION;

--
-- Ограничения внешнего ключа таблицы `zal_has_cinemaseans`
--
ALTER TABLE `zal_has_cinemaseans`
  ADD CONSTRAINT `fk_zal_has_cinemaSeans_cinemaSeans1` FOREIGN KEY (`cinemaSeans_idCinemaSeans`) REFERENCES `cinemaseans` (`idCinemaSeans`) ON DELETE CASCADE ON UPDATE NO ACTION,
  ADD CONSTRAINT `fk_zal_has_cinemaSeans_zal1` FOREIGN KEY (`zal_idZal`) REFERENCES `zal` (`idZal`) ON DELETE CASCADE ON UPDATE NO ACTION;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
