package ec.edu.ups.expresscargo.repository.mappers;

import java.util.List;

import ec.edu.ups.expresscargo.exception.PersistenceException;
import ec.edu.ups.expresscargo.model.Cliente;
import ec.edu.ups.expresscargo.repository.RecordMapper;
import ec.edu.ups.expresscargo.util.CsvEscapeUtil;
import ec.edu.ups.expresscargo.util.DateTimeUtil;

public class ClienteMapper implements RecordMapper<Cliente> {

    @Override
    public String serialize(Cliente c) {
        return String.join("|",
                CsvEscapeUtil.escape(c.getIdentificacion()),
                CsvEscapeUtil.escape(c.getNombres()),
                CsvEscapeUtil.escape(c.getApellidos()),
                CsvEscapeUtil.escape(c.getTelefono()),
                CsvEscapeUtil.escape(c.getDireccion()),
                CsvEscapeUtil.escape(c.getCiudad()),
                CsvEscapeUtil.escape(c.getCorreo()),
                DateTimeUtil.formatIso(c.getFechaCreacion()),
                String.valueOf(c.isActivo()));
    }

    @Override
    public Cliente deserialize(String line) throws PersistenceException {
        List<String> p = CsvEscapeUtil.split(line, '|');
        if (p.size() < 9) {
            throw new PersistenceException("Registro de cliente corrupto o incompleto.");
        }
        return new Cliente(
                CsvEscapeUtil.unescape(p.get(0)),
                CsvEscapeUtil.unescape(p.get(1)),
                CsvEscapeUtil.unescape(p.get(2)),
                CsvEscapeUtil.unescape(p.get(3)),
                CsvEscapeUtil.unescape(p.get(4)),
                CsvEscapeUtil.unescape(p.get(5)),
                CsvEscapeUtil.unescape(p.get(6)),
                DateTimeUtil.parseIso(p.get(7)),
                Boolean.parseBoolean(p.get(8)));
    }
}
