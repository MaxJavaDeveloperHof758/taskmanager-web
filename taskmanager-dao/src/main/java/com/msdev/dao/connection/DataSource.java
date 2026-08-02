package com.msdev.dao.connection;

import com.msdev.dao.util.PropertiesUtil;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class DataSource {
    private final HikariConfig config=new HikariConfig();
    private HikariDataSource dataSource;
    public DataSource(){
        String DATASOURCE_URL = "datasource.url";
        String DATASOURCE_USERNAME = "datasource.username";
        String DATASOURCE_PASSWORD = "datasource.password";
        configureHikariCP(PropertiesUtil.get(DATASOURCE_URL),
                PropertiesUtil.get(DATASOURCE_USERNAME),
                PropertiesUtil.get(DATASOURCE_PASSWORD));
        }
    public DataSource(String url, String username, String password){
        var hikariDataSource = configureHikariCP(url, username, password);
    }

    private HikariDataSource configureHikariCP(String url, String username, String password){
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        config.addDataSourceProperty( "cachePrepStmts" , "true" );
        config.addDataSourceProperty( "prepStmtCacheSize" , "250" );
        config.addDataSourceProperty( "prepStmtCacheSqlLimit" , "2048" );
        dataSource= new HikariDataSource(config);
        return dataSource;
    }
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}
