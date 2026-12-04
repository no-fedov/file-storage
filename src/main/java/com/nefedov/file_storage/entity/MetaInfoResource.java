package com.nefedov.file_storage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "metainformation_resource",
        uniqueConstraints = {
                @UniqueConstraint(name = "unique_user_object", columnNames = {"user_id", "object_name"})
        })
@ToString(onlyExplicitlyIncluded = true)
public class MetaInfoResource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @Column(name = "current_name", unique = true, nullable = false)
    @Setter
    @ToString.Include
    private String currentName;

    @Column(name = "object_name", nullable = false)
    private String objectName;

    @Setter
    private Long size;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User owner;

    public MetaInfoResource(String currentName, String objectName, Long size, User owner) {
        this.currentName = currentName;
        this.objectName = objectName;
        this.owner = owner;
        this.size = size;
    }
}
