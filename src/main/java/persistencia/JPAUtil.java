package persistencia;

import java.util.HashMap;
import java.util.Map;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public final class JPAUtil {
    private static final EntityManagerFactory EMF = crearEMF();

    private JPAUtil() {}

    private static EntityManagerFactory crearEMF() {
        String password = System.getenv("DB_PASSWORD");

        if (password == null || password.trim().isEmpty()) {
            throw new IllegalStateException("Falta configurar DB_PASSWORD");
        }

        Map<String, Object> propiedades = new HashMap<String, Object>();
        propiedades.put("javax.persistence.jdbc.password", password);

        return Persistence.createEntityManagerFactory(
                "clinicaOdontologicaPU",
                propiedades
        );
    }

    public static EntityManagerFactory getEntityManagerFactory() {
        return EMF;
    }
}