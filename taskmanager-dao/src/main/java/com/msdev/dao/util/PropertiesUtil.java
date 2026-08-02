package com.msdev.dao.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class PropertiesUtil {
    private static final Properties PROPERTIES=new Properties();

    static{
        loadProperties();
    }

    private static void loadProperties() {
        try (var inputStream = PropertiesUtil.class.getClassLoader().getResourceAsStream("datasource.properties")) {
            PROPERTIES.load(inputStream);
        }catch (IOException ex){
            throw new RuntimeException(ex);
        }
    }
    public static String get(String key){
        return PROPERTIES.getProperty(key);
    }

    private PropertiesUtil(){}
}
