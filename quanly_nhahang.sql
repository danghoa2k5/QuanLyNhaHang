SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

-- cơ sở dữ liệu: `quanly_nhahang`

CREATE TABLE `areas` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `areas` (`id`, `name`) VALUES
(1, 'Tầng 1'),
(2, 'Tầng 2');

CREATE TABLE `categories` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `categories` (`id`, `name`, `description`) VALUES
(1, 'Món chính', 'Các món cơm, lẩu, nướng đặc trưng'),
(2, 'Khai vị', 'Salad, súp, gỏi nhẹ'),
(3, 'Đồ uống', 'Nước ngọt, bia, trà, cà phê');

CREATE TABLE `dining_tables` (
  `id` int(11) NOT NULL,
  `name` varchar(50) NOT NULL,
  `area_id` int(11) NOT NULL,
  `seats` int(11) NOT NULL DEFAULT 4,
  `status` varchar(30) NOT NULL DEFAULT 'Trống'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `dining_tables` (`id`, `name`, `area_id`, `seats`, `status`) VALUES
(1, 'Bàn 01', 1, 4, 'TRONG'),
(2, 'Bàn 02', 1, 4, 'TRONG'),
(3, 'Bàn 03', 1, 6, 'TRONG'),
(4, 'Bàn VIP 1', 2, 10, 'CO_KHACH'),
(5, 'Bàn 5', 2, 8, 'TRONG');

CREATE TABLE `dishes` (
  `id` int(11) NOT NULL,
  `code` varchar(20) DEFAULT NULL,
  `name` varchar(150) NOT NULL,
  `category_id` int(11) NOT NULL,
  `price` double NOT NULL,
  `status` varchar(50) NOT NULL DEFAULT 'Còn món',
  `image` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `dishes` (`id`, `code`, `name`, `category_id`, `price`, `status`, `image`) VALUES
(1, 'M001', 'Lẩu Thái Hải Sản', 1, 250000, 'DANG_BAN', 'lẩu thái hải sản.jpg'),
(2, 'M002', 'Cơm chiên dương châu', 1, 65000, 'DANG_BAN', 'cơm chiên hải sản idonesia.jpeg'),
(3, 'M003', 'Salad cá ngừ', 2, 55000, 'DANG_BAN', 'salad cá ngừ.jpg'),
(4, 'M004', 'Trà đào cam sả', 3, 35000, 'DANG_BAN', 'trà đào cam sả.jpg'),
(5, 'M005', 'Gà sốt tiêu đen', 1, 100000, 'DANG_BAN', 'gà sốt tiêu đen.jpg'),
(7, 'M006', 'tôm alaska', 1, 2500000, 'DANG_BAN', 'tôm alaska.jpg'),
(9, 'M007', 'sữa chua đánh đá', 3, 40000, 'DANG_BAN', 'sữa chua đánh đá');

CREATE TABLE `invoices` (
  `id` int(11) NOT NULL,
  `table_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `paid_at` datetime DEFAULT NULL,
  `discount_percent` double NOT NULL DEFAULT 0,
  `total_amount` double NOT NULL DEFAULT 0,
  `status` varchar(30) NOT NULL DEFAULT 'Chưa thanh toán'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `invoices` (`id`, `table_id`, `user_id`, `created_at`, `paid_at`, `discount_percent`, `total_amount`, `status`) VALUES
(1, 5, 1, '2026-12-03 03:03:18', '2026-12-03 03:03:32', 0, 100000, 'Đã thanh toán'),
(2, 5, 1, '2026-12-03 09:33:36', '2026-12-10 07:13:17', 0, 100000, 'Đã thanh toán'),
(3, 1, 1, '2026-12-10 07:42:06', '2026-12-10 07:42:19', 0, 675000, 'Đã thanh toán'),
(4, 3, 1, '2026-12-15 13:32:02', NULL, 0, 0, 'Đã hủy'),
(5, 4, 1, '2026-12-15 14:46:18', '2026-12-15 22:17:05', 0, 2500000, 'Đã thanh toán'),
(6, 5, 1, '2026-12-15 16:23:43', '2026-12-15 16:23:52', 0, 160000, 'Đã thanh toán'),
(7, 4, 2, '2026-12-16 14:09:43', NULL, 0, 0, 'Chưa thanh toán');

CREATE TABLE `invoice_details` (
  `id` int(11) NOT NULL,
  `invoice_id` int(11) NOT NULL,
  `dish_id` int(11) NOT NULL,
  `quantity` int(11) NOT NULL DEFAULT 1,
  `unit_price` double NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `invoice_details` (`id`, `invoice_id`, `dish_id`, `quantity`, `unit_price`) VALUES
(1, 1, 5, 1, 100000),
(2, 2, 5, 1, 100000),
(3, 3, 1, 1, 250000),
(4, 3, 5, 1, 100000),
(5, 3, 2, 5, 65000),
(7, 4, 1, 4, 250000),
(8, 5, 7, 1, 2500000),
(9, 6, 9, 4, 40000),
(10, 7, 9, 1, 40000);

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(64) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `role` varchar(20) NOT NULL DEFAULT 'STAFF'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `users` (`id`, `username`, `password`, `full_name`, `role`) VALUES
(1, 'sadsad', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'nhat anh', 'ADMIN'),
(2, 'sadsadd', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'nhatanh', 'STAFF');

-- Chỉ mục cho các bảng
ALTER TABLE `areas`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`);

ALTER TABLE `categories`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`);

ALTER TABLE `dining_tables`
  ADD PRIMARY KEY (`id`),
  ADD KEY `area_id` (`area_id`);

ALTER TABLE `dishes`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `code` (`code`),
  ADD KEY `category_id` (`category_id`);

ALTER TABLE `invoices`
  ADD PRIMARY KEY (`id`),
  ADD KEY `table_id` (`table_id`),
  ADD KEY `user_id` (`user_id`);

ALTER TABLE `invoice_details`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_invoice_dish` (`invoice_id`,`dish_id`),
  ADD KEY `dish_id` (`dish_id`);

ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

-- AUTO_INCREMENT cho các bảng
ALTER TABLE `areas`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

ALTER TABLE `categories`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

ALTER TABLE `dining_tables`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

ALTER TABLE `dishes`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

ALTER TABLE `invoices`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

ALTER TABLE `invoice_details`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

-- Ràng buộc khóa ngoại
ALTER TABLE `dining_tables`
  ADD CONSTRAINT `dining_tables_ibfk_1` FOREIGN KEY (`area_id`) REFERENCES `areas` (`id`) ON DELETE CASCADE;

ALTER TABLE `dishes`
  ADD CONSTRAINT `dishes_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`) ON DELETE CASCADE;

ALTER TABLE `invoices`
  ADD CONSTRAINT `invoices_ibfk_1` FOREIGN KEY (`table_id`) REFERENCES `dining_tables` (`id`),
  ADD CONSTRAINT `invoices_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

ALTER TABLE `invoice_details`
  ADD CONSTRAINT `invoice_details_ibfk_1` FOREIGN KEY (`invoice_id`) REFERENCES `invoices` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `invoice_details_ibfk_2` FOREIGN KEY (`dish_id`) REFERENCES `dishes` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
