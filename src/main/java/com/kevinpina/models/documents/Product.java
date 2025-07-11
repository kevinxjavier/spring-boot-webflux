package com.kevinpina.models.documents;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
@Document(collection = "product", collation = "en") // SQL @Entity, NoSQL @Document
public class Product {

    @Id
    private String id;

    @NonNull
    private String name;

    @NonNull
    private Float price;

    private Date createAt;

}
