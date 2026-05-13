package com.railbook.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "app_config")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AppConfig {

    @Id
    @Column(name = "config_key")
    private String key;

    @Column(name = "config_value")
    private String value;
}