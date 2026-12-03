package ec.edu.ups.expresscargo.repository.mappers;

import java.math.BigDecimal;
import java.util.List;

import ec.edu.ups.expresscargo.exception.PersistenceException;
import ec.edu.ups.expresscargo.model.Tarifa;
import ec.edu.ups.expresscargo.repository.RecordMapper;
import ec.edu.ups.expresscargo.util.CsvEscapeUtil;
import ec.edu.ups.expresscargo.util.DateTimeUtil;

public class TarifaMapper implements RecordMapper<Tarifa> {

    @Override
    public String serialize(Tarifa t) {
        return String.join("|",
                CsvEscapeUtil.escape(t.getCodigo()),
                CsvEscapeUtil.escape(t.getCodigoRuta()),
                t.getTarifaBase().toPlainString(),
                t.getPrecioPorKg().toPlainString(),
                CsvEscapeUtil.escape(t.getDescripcion()),
                DateTimeUtil.formatIso(t.getFechaCreacion()),
                String.valueOf(t.isActivo()));
    }

    @Override
    public Tarifa deserialize(String line) throws PersistenceException {
        List<String> p = CsvEscapeUtil.split(line, '|');
        if (p.size() < 7) {
            throw new PersistenceException("Registro de tarifa corrupto o incompleto.");
        }
        try {
            return new Tarifa(
                    CsvEscapeUtil.unescape(p.get(0)),
                    CsvEscapeUtil.unescape(p.get(1)),
                    new BigDecimal(p.get(2)),
                    new BigDecimal(p.get(3)),
                    CsvEscapeUtil.unescape(p.get(4)),
                    DateTimeUtil.parseIso(p.get(5)),
                    Boolean.parseBoolean(p.get(6)));
        } catch (NumberFormatException ex) {
            throw new PersistenceException("Error numérico al leer un registro de tarifa.", ex);
        }
    }
}
