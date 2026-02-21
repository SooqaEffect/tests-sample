package com.chatbot.utils;

import com.chatbot.config.TestConfig;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.*;

/**
 * Переиспользуемый класс для работы с базой данных
 * Позволяет выполнять запросы и проверять данные в таблицах
 */
@Slf4j
public class DatabaseHelper {
    
    private static DatabaseHelper instance;
    private final TestConfig config;
    private Connection connection;
    
    private DatabaseHelper() {
        this.config = TestConfig.getInstance();
        initializeDriver();
    }
    
    public static DatabaseHelper getInstance() {
        if (instance == null) {
            synchronized (DatabaseHelper.class) {
                if (instance == null) {
                    instance = new DatabaseHelper();
                }
            }
        }
        return instance;
    }
    
    private void initializeDriver() {
        try {
            Class.forName(config.getDbDriver());
            log.info("JDBC драйвер загружен: {}", config.getDbDriver());
        } catch (ClassNotFoundException e) {
            log.error("Не удалось загрузить JDBC драйвер", e);
            throw new RuntimeException("JDBC драйвер не найден", e);
        }
    }
    
    /**
     * Получить соединение с БД
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(
                    config.getDbUrl(),
                    config.getDbUser(),
                    config.getDbPassword()
                );
                log.info("Установлено соединение с БД: {}", config.getDbUrl());
            }
            return connection;
        } catch (SQLException e) {
            log.error("Ошибка подключения к БД", e);
            throw new RuntimeException("Не удалось подключиться к БД", e);
        }
    }
    
    /**
     * Закрыть соединение с БД
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                log.info("Соединение с БД закрыто");
            } catch (SQLException e) {
                log.error("Ошибка при закрытии соединения", e);
            }
        }
    }
    
    /**
     * Выполнить SELECT запрос и получить список результатов
     * @param query SQL запрос
     * @param params параметры для PreparedStatement
     * @return список записей, каждая запись - Map<название_колонки, значение>
     */
    public List<Map<String, Object>> executeQuery(String query, Object... params) {
        List<Map<String, Object>> results = new ArrayList<>();
        
        try (PreparedStatement stmt = getConnection().prepareStatement(query)) {
            setParameters(stmt, params);
            
            log.debug("Выполнение запроса: {}", query);
            try (ResultSet rs = stmt.executeQuery()) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();
                
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = metaData.getColumnName(i);
                        Object value = rs.getObject(i);
                        row.put(columnName, value);
                    }
                    results.add(row);
                }
            }
            log.info("Запрос выполнен успешно. Получено записей: {}", results.size());
        } catch (SQLException e) {
            log.error("Ошибка выполнения запроса: {}", query, e);
            throw new RuntimeException("Ошибка выполнения SQL запроса", e);
        }
        
        return results;
    }
    
    /**
     * Выполнить UPDATE/INSERT/DELETE запрос
     * @param query SQL запрос
     * @param params параметры для PreparedStatement
     * @return количество затронутых строк
     */
    public int executeUpdate(String query, Object... params) {
        try (PreparedStatement stmt = getConnection().prepareStatement(query)) {
            setParameters(stmt, params);
            
            log.debug("Выполнение update: {}", query);
            int rowsAffected = stmt.executeUpdate();
            log.info("Update выполнен успешно. Затронуто строк: {}", rowsAffected);
            return rowsAffected;
        } catch (SQLException e) {
            log.error("Ошибка выполнения update: {}", query, e);
            throw new RuntimeException("Ошибка выполнения SQL update", e);
        }
    }
    
    /**
     * Получить одну запись из таблицы
     * @param tableName название таблицы
     * @param whereClause условие WHERE (без слова WHERE)
     * @param params параметры для условия
     * @return запись в виде Map или null если не найдена
     */
    public Map<String, Object> getRowFromTable(String tableName, String whereClause, Object... params) {
        String query = String.format("SELECT * FROM %s WHERE %s", tableName, whereClause);
        List<Map<String, Object>> results = executeQuery(query, params);
        return results.isEmpty() ? null : results.get(0);
    }
    
    /**
     * Получить все записи из таблицы
     * @param tableName название таблицы
     * @return список всех записей
     */
    public List<Map<String, Object>> getAllRowsFromTable(String tableName) {
        String query = String.format("SELECT * FROM %s", tableName);
        return executeQuery(query);
    }
    
    /**
     * Получить значение конкретного поля из таблицы
     * @param tableName название таблицы
     * @param columnName название колонки
     * @param whereClause условие WHERE
     * @param params параметры для условия
     * @return значение поля или null
     */
    public Object getColumnValue(String tableName, String columnName, String whereClause, Object... params) {
        String query = String.format("SELECT %s FROM %s WHERE %s", columnName, tableName, whereClause);
        List<Map<String, Object>> results = executeQuery(query, params);
        
        if (results.isEmpty()) {
            return null;
        }
        return results.get(0).get(columnName);
    }
    
    /**
     * Проверить существование записи в таблице
     * @param tableName название таблицы
     * @param whereClause условие WHERE
     * @param params параметры для условия
     * @return true если запись существует
     */
    public boolean recordExists(String tableName, String whereClause, Object... params) {
        String query = String.format("SELECT COUNT(*) as cnt FROM %s WHERE %s", tableName, whereClause);
        List<Map<String, Object>> results = executeQuery(query, params);
        
        if (results.isEmpty()) {
            return false;
        }
        long count = ((Number) results.get(0).get("cnt")).longValue();
        return count > 0;
    }
    
    /**
     * Получить количество записей в таблице
     * @param tableName название таблицы
     * @return количество записей
     */
    public long getRowCount(String tableName) {
        String query = String.format("SELECT COUNT(*) as cnt FROM %s", tableName);
        List<Map<String, Object>> results = executeQuery(query);
        return ((Number) results.get(0).get("cnt")).longValue();
    }
    
    /**
     * Получить количество записей в таблице с условием
     * @param tableName название таблицы
     * @param whereClause условие WHERE
     * @param params параметры для условия
     * @return количество записей
     */
    public long getRowCount(String tableName, String whereClause, Object... params) {
        String query = String.format("SELECT COUNT(*) as cnt FROM %s WHERE %s", tableName, whereClause);
        List<Map<String, Object>> results = executeQuery(query, params);
        return ((Number) results.get(0).get("cnt")).longValue();
    }
    
    /**
     * Удалить все записи из таблицы
     * @param tableName название таблицы
     * @return количество удаленных записей
     */
    public int truncateTable(String tableName) {
        String query = String.format("DELETE FROM %s", tableName);
        return executeUpdate(query);
    }
    
    /**
     * Удалить записи из таблицы с условием
     * @param tableName название таблицы
     * @param whereClause условие WHERE
     * @param params параметры для условия
     * @return количество удаленных записей
     */
    public int deleteFromTable(String tableName, String whereClause, Object... params) {
        String query = String.format("DELETE FROM %s WHERE %s", tableName, whereClause);
        return executeUpdate(query, params);
    }
    
    /**
     * Вставить запись в таблицу
     * @param tableName название таблицы
     * @param data данные для вставки (название_колонки -> значение)
     * @return количество вставленных записей
     */
    public int insertIntoTable(String tableName, Map<String, Object> data) {
        if (data.isEmpty()) {
            throw new IllegalArgumentException("Данные для вставки не могут быть пустыми");
        }
        
        StringBuilder columns = new StringBuilder();
        StringBuilder placeholders = new StringBuilder();
        List<Object> values = new ArrayList<>();
        
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            if (columns.length() > 0) {
                columns.append(", ");
                placeholders.append(", ");
            }
            columns.append(entry.getKey());
            placeholders.append("?");
            values.add(entry.getValue());
        }
        
        String query = String.format("INSERT INTO %s (%s) VALUES (%s)", 
            tableName, columns, placeholders);
        
        return executeUpdate(query, values.toArray());
    }
    
    /**
     * Обновить записи в таблице
     * @param tableName название таблицы
     * @param data данные для обновления (название_колонки -> значение)
     * @param whereClause условие WHERE
     * @param whereParams параметры для условия WHERE
     * @return количество обновленных записей
     */
    public int updateTable(String tableName, Map<String, Object> data, String whereClause, Object... whereParams) {
        if (data.isEmpty()) {
            throw new IllegalArgumentException("Данные для обновления не могут быть пустыми");
        }
        
        StringBuilder setClause = new StringBuilder();
        List<Object> values = new ArrayList<>();
        
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            if (setClause.length() > 0) {
                setClause.append(", ");
            }
            setClause.append(entry.getKey()).append(" = ?");
            values.add(entry.getValue());
        }
        
        // Добавляем параметры WHERE к списку значений
        Collections.addAll(values, whereParams);
        
        String query = String.format("UPDATE %s SET %s WHERE %s", 
            tableName, setClause, whereClause);
        
        return executeUpdate(query, values.toArray());
    }
    
    /**
     * Установить параметры для PreparedStatement
     */
    private void setParameters(PreparedStatement stmt, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
    }
}
