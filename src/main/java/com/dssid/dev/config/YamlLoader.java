package com.dssid.dev.config;

import com.dssid.dev.config.database.Persistence;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;

public class YamlLoader {

    public static Persistence carregar() {

        Yaml yaml = new Yaml();

        InputStream inputStream = YamlLoader.class
                .getClassLoader()
                .getResourceAsStream("application.yml");

        return yaml.loadAs(inputStream, Persistence.class);
    }
}
