<?php
// backend/config/database.php
declare(strict_types=1);

class Database {
    private string $host = "localhost";
    private string $db_name = "furniture_db";
    private string $username = "root";
    private string $password = ""; // Default Laragon & XAMPP kosong
    private ?PDO $conn = null;

    public function __construct(string $dbName = "furniture_db") {
        $this->db_name = $dbName;
    }

    /**
     * Mendapatkan koneksi PDO ke database furniture_db
     */
    public function getConnection(): ?PDO {
        if ($this->conn !== null) {
            return $this->conn;
        }

        try {
            $dsn = "mysql:host=" . $this->host . ";dbname=" . $this->db_name . ";charset=utf8mb4";
            $options = [
                PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
                PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
                PDO::ATTR_EMULATE_PREPARES   => false,
            ];

            $this->conn = new PDO($dsn, $this->username, $this->password, $options);
            return $this->conn;
        } catch (PDOException $e) {
            return null;
        }
    }

    /**
     * Mendapatkan koneksi mentah ke MySQL server (tanpa db_name)
     * Berguna untuk pengecekan & pembuatan database otomatis di setup_db.php
     */
    public function getRawConnection(): ?PDO {
        try {
            $dsn = "mysql:host=" . $this->host . ";charset=utf8mb4";
            $options = [
                PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
                PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            ];
            return new PDO($dsn, $this->username, $this->password, $options);
        } catch (PDOException $e) {
            return null;
        }
    }

    public function getDbName(): string {
        return $this->db_name;
    }
}
