package ec.edu.ups.expresscargo.repository.mappers;

import java.util.List;

import ec.edu.ups.expresscargo.exception.PersistenceException;
import ec.edu.ups.expresscargo.model.Ruta;
import ec.edu.ups.expresscargo.repository.RecordMapper;
import ec.edu.ups.expresscargo.util.CsvEscapeUtil;
import ec.edu.ups.expresscargo.util.DateTimeUtil;

public class RutaMapper implements RecordMapper<Ruta> {

    @Override
    public String serialize(Ruta r) {
        return String.join("|",
                CsvEscapeUtil.escape(r.getCodigo()),
                CsvEscapeUtil.escape(r.getCodigoSucursalOrigen()),
                CsvEscapeUtil.escape(r.getCodigoSucursalDestino()),
                String.valueOf(r.getDistanciaKm()),
                String.valueOf(r.getTiempoEstimadoHoras()),
                DateTimeUtil.formatIso(r.getFechaCreacion()),
                String.valueOf(r.isActivo()));
    }

    @Override
    public Ruta deserialize(String line) throws PersistenceException {
        List<String> p = CsvEscapeUtil.split(line, '|');
        if (p.size() < 7) {
            throw new PersistenceException("Registro de ruta corrupto o incompleto.");
        }
        try {
            return new Ruta(
                    CsvEscapeUtil.unescape(p.get(0)),
                    CsvEscapeUtil.unescape(p.get(1)),
                    CsvEscapeUtil.unescape(p.get(2)),
                    Double.parseDouble(p.get(3)),
                    Integer.parseInt(p.get(4)),
                    DateTimeUtil.parseIso(p.get(5)),
                    Boolean.parseBoolean(p.get(6)));
        } catch (NumberFormatException ex) {
            throw new PersistenceException("Error numérico al leer un registro de ruta.", ex);
        }
    }
}
