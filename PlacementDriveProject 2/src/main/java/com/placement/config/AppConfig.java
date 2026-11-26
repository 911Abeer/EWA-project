package com.placement.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import javax.sql.DataSource;
import java.sql.*;
import java.io.PrintWriter;
import java.util.logging.Logger;

@Configuration
@ComponentScan(basePackages="com.placement")
@PropertySource("classpath:application.properties")
public class AppConfig {
    @Value("${db.url}") private String url;
    @Value("${db.username}") private String username;
    @Value("${db.password}") private String password;

    @Bean
    public DataSource dataSource(){ return new SimpleDataSource(url,username,password); }

    // Keeps the project on plain JDBC; no Spring JDBC module is required.
    private record SimpleDataSource(String url,String username,String password) implements DataSource {
        public Connection getConnection() throws SQLException { return DriverManager.getConnection(url,username,password); }
        public Connection getConnection(String u,String p) throws SQLException { return DriverManager.getConnection(url,u,p); }
        public PrintWriter getLogWriter(){return DriverManager.getLogWriter();}
        public void setLogWriter(PrintWriter out)throws SQLException{DriverManager.setLogWriter(out);}
        public void setLoginTimeout(int seconds)throws SQLException{DriverManager.setLoginTimeout(seconds);}
        public int getLoginTimeout()throws SQLException{return DriverManager.getLoginTimeout();}
        public Logger getParentLogger(){return Logger.getLogger("global");}
        public <T>T unwrap(Class<T> iface)throws SQLException{if(iface.isInstance(this))return iface.cast(this);throw new SQLException("Not a wrapper");}
        public boolean isWrapperFor(Class<?> iface){return iface.isInstance(this);}
    }
}
