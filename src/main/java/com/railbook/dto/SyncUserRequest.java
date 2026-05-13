package com.railbook.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class SyncUserRequest {
    private String uid;
    private String name;
    private String email;
    private String photoURL;
}