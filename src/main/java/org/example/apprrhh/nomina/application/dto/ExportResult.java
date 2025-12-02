package org.example.apprrhh.nomina.application.dto;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Objects;

public record ExportResult(String fileName, byte[] bytes, String contentType) {
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ExportResult that = (ExportResult) o;
        return Objects.equals(fileName, that.fileName)
                && Arrays.equals(bytes, that.bytes)
                && Objects.equals(contentType, that.contentType);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(fileName, contentType);
        result = 31 * result + Arrays.hashCode(bytes);
        return result;
    }

    @NotNull
    @Override
    public String toString() {
        return "ExportResult{fileName='%s', bytes.length=%d, contentType='%s'}".formatted(fileName, bytes != null ? bytes.length : 0, contentType);
    }
}
