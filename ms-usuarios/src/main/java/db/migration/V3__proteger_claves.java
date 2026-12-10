package db.migration;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class V3__proteger_claves extends BaseJavaMigration {
    @Override
    public void migrate(Context context) throws Exception {
        var encoder = new BCryptPasswordEncoder();
        var connection = context.getConnection();
        try (var select = connection.prepareStatement("SELECT id_usuario, password FROM usuarios");
             var update = connection.prepareStatement("UPDATE usuarios SET password = ? WHERE id_usuario = ?");
             var rows = select.executeQuery()) {
            while (rows.next()) {
                update.setString(1, encoder.encode(rows.getString("password")));
                update.setInt(2, rows.getInt("id_usuario"));
                update.addBatch();
            }
            update.executeBatch();
        }
    }
}
