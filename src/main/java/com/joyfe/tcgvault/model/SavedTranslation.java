package com.joyfe.tcgvault.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

// Traducción ya hecha. La clave es la imagen: así sirve aunque se quite la colección y se vuelva a importar
@Entity
@Table(name = "translations")
public class SavedTranslation {

    @Id
    private String imageFile;
    @JdbcTypeCode(SqlTypes.JSON)
    private CardTranslation translation;

    protected SavedTranslation() {
    }

    public SavedTranslation(String imageFile, CardTranslation translation) {
        this.imageFile = imageFile;
        this.translation = translation;
    }

    public CardTranslation getTranslation() {
        return translation;
    }
}
