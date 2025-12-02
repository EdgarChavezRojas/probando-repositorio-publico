package org.example.apprrhh.shared.config;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.usertype.UserType;
import java.io.Serializable;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Arrays;

// Esta clase PGVectorType implementa un UserType personalizado de Hibernate para mapear el tipo vector de la extensión pgvector en PostgreSQL a un arreglo float[] en Java.
// Es necesaria porque Hibernate/JPA no soporta nativamente el tipo vector, y sin este UserType, los datos se guardarían como character varying, generando errores de tipo.
// El UserType permite la conversión bidireccional entre el tipo nativo vector y float[], tanto al guardar como al recuperar datos.
public class PGVectorType implements UserType<float[]> {
    // Indica que el tipo SQL es OTHER, necesario para tipos personalizados como vector
    @Override
    public int getSqlType() {
        return Types.OTHER;
    }

    // Especifica que el tipo Java retornado es float[]
    @Override
    public Class<float[]> returnedClass() {
        return float[].class;
    }

    // Compara dos arreglos float[] para igualdad
    @Override
    public boolean equals(float[] x, float[] y) {
        return Arrays.equals(x, y);
    }

    // Calcula el hashCode de un arreglo float[]
    @Override
    public int hashCode(float[] x) {
        return Arrays.hashCode(x);
    }

    // Convierte el valor de la base de datos (vector) a float[] en Java
    @Override
    public float[] nullSafeGet(ResultSet rs, int position, SharedSessionContractImplementor session, Object owner) throws SQLException {
        String value = rs.getString(position);
        if (value == null) return new float[0]; // Devuelve arreglo vacío en vez de null
        // Elimina corchetes y espacios, y convierte el string a float[]
        value = value.replaceAll("[\\[\\] ]", "");
        String[] parts = value.split(",");
        float[] result = new float[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Float.parseFloat(parts[i]);
        }
        return result;
    }

    // Convierte el arreglo float[] en el formato textual que espera pgvector para guardar en la base de datos
    @Override
    public void nullSafeSet(PreparedStatement st, float[] value, int index, SharedSessionContractImplementor session) throws SQLException {
        if (value == null) {
            st.setNull(index, Types.OTHER);
        } else {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < value.length; i++) {
                sb.append(value[i]);
                if (i < value.length - 1) sb.append(",");
            }
            sb.append("]");
            st.setObject(index, sb.toString(), Types.OTHER);
        }
    }

    // Realiza una copia profunda del arreglo float[]
    @Override
    public float[] deepCopy(float[] value) {
        return value == null ? null : Arrays.copyOf(value, value.length);
    }

    // Indica que el tipo es mutable
    @Override
    public boolean isMutable() {
        return true;
    }

    // Métodos para serialización/deserialización y reemplazo, requeridos por UserType
    @Override
    public Serializable disassemble(float[] value) {
        return deepCopy(value);
    }

    @Override
    public float[] assemble(Serializable cached, Object owner) {
        return deepCopy((float[]) cached);
    }

    @Override
    public float[] replace(float[] original, float[] target, Object owner) {
        return deepCopy(original);
    }
}
