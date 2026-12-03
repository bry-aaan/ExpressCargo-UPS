package ec.edu.ups.expresscargo.repository.mappers;

import java.util.List;

import ec.edu.ups.expresscargo.exception.PersistenceException;
import ec.edu.ups.expresscargo.model.Sucursal;
import ec.edu.ups.expresscargo.repository.RecordMapper;
import ec.edu.ups.expresscargo.util.CsvEscapeUtil;
import ec.edu.ups.expresscargo.util.DateTimeUtil;

public class SucursalMapper implements RecordMapper<Sucursal> {

    @Override
    public String serialize(Sucursal s) {
        return String.join("|",
                CsvEscapeUtil.escape(s.getCodigo()),
                CsvEscapeUtil.escape(s.getNombre()),
                CsvEscapeUtil.escape(s.getCiudad()),
                CsvEscapeUtil.escape(s.getDireccion()),
                CsvEscapeUtil.escape(s.getTelefono()),
                DateTimeUtil.formatIso(s.getFechaCreacion()),
                String.valueOf(s.isActivo()));
    }

    @Override
    public Sucursal deserialize(String line) throws PersistenceException {
        List<String> p = CsvEscapeUtil.split(line, '|');
        if (p.size() < 7) {
            throw new PersistenceException("Registro de sucursal corrupto o incompleto.");
        }
        return new Sucursal(
                CsvEscapeUtil.unescape(p.get(0)),
                CsvEscapeUtil.unescape(p.get(1)),
                CsvEscapeUtil.unescape(p.get(2)),
                CsvEscapeUtil.unescape(p.get(3)),
                CsvEscapeUtil.unescape(p.get(4)),
                DateTimeUtil.parseIso(p.get(5)),
                Boolean.parseBoolean(p.get(6)));
    }
}
