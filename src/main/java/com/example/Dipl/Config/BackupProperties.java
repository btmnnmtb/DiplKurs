package com.example.Dipl.Config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "backup")
public class BackupProperties {
    private boolean enabled;
    private String cron;
    private String dir;
    private String dbName;
    private String dbUser;
    private String dbPassword;
    private String dbHost;
    private int dbPort;
    private String pgDumpPath;
    private String psqlPath;
}