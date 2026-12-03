package ec.edu.ups.expresscargo.repository.mappers;

import java.util.List;

import ec.edu.ups.expresscargo.exception.PersistenceException;
import ec.edu.ups.expresscargo.model.Rol;
import ec.edu.ups.expresscargo.model.Usuario;
import ec.edu.ups.expresscargo.repository.RecordMapper;
import ec.edu.ups.expresscargo.util.CsvEscapeUtil;
import ec.edu.ups.expresscargo.util.DateTimeUtil;

public class UsuarioMapper implements RecordMapper<Usuario> {

    @Override
    public String serialize(Usuario u) {
        return String.join("|",
                CsvEscapeUtil.escape(u.getUsername()),
                CsvEscapeUtil.escape(u.getPassword()),
                CsvEscapeUtil.escape(u.getRol().name()),
                CsvEscapeUtil.escape(u.getIdentificacion()),
                CsvEscapeUtil.escape(u.getNombres()),
                CsvEscapeUtil.escape(u.getApellidos()),
                CsvEscapeUtil.escape(u.getTelefono()),
                CsvEscapeUtil.escape(u.getCorreo()),
                DateTimeUtil.formatIso(u.getFechaCreacion()),
                String.valueOf(u.isActivo()));
    }

    @Override
    public Usuario deserialize(String line) throws PersistenceException {
        List<String> p = CsvEscapeUtil.split(line, '|');
        if (p.size() < 10) {
            throw new PersistenceException("Registro de usuario corrupto o incompleto.");
        }
        try {
            return new Usuario(
                    CsvEscapeUtil.unescape(p.get(0)),
                    CsvEscapeUtil.unescape(p.get(1)),
                    Rol.fromString(CsvEscapeUtil.unescape(p.get(2))),
                    CsvEscapeUtil.unescape(p.get(3)),
                    CsvEscapeUtil.unescape(p.get(4)),
                    CsvEscapeUtil.unescape(p.get(5)),
                    CsvEscapeUtil.unescape(p.get(6)),
                    CsvEscapeUtil.unescape(p.get(7)),
                    DateTimeUtil.parseIso(p.get(8)),
                    Boolean.parseBoolean(p.get(9)));
        } catch (IllegalArgumentException ex) {
            throw new PersistenceException("Error al interpretar un registro de usuario.", ex);
        }
    }
}
