package ec.edu.ups.expresscargo.repository.mappers;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import ec.edu.ups.expresscargo.exception.PersistenceException;
import ec.edu.ups.expresscargo.model.Envio;
import ec.edu.ups.expresscargo.model.EstadoEnvio;
import ec.edu.ups.expresscargo.model.MovimientoEnvio;
import ec.edu.ups.expresscargo.repository.RecordMapper;
import ec.edu.ups.expresscargo.util.CsvEscapeUtil;
import ec.edu.ups.expresscargo.util.DateTimeUtil;

public class EnvioMapper implements RecordMapper<Envio> {

    @Override
    public String serialize(Envio e) {
        StringBuilder historialEncoded = new StringBuilder();
        List<MovimientoEnvio> movimientos = e.getHistorial();
        for (int i = 0; i < movimientos.size(); i++) {
            MovimientoEnvio m = movimientos.get(i);
            if (i > 0) {
                historialEncoded.append('~');
            }
            historialEncoded
                    .append(DateTimeUtil.formatIso(m.getFechaHora()))
                    .append('^')
                    .append(m.getEstado().name())
                    .append('^')
                    .append(CsvEscapeUtil.escape(m.getUsuarioResponsable()))
                    .append('^')
                    .append(CsvEscapeUtil.escape(m.getObservacion()));
        }

        return String.join("|",
                CsvEscapeUtil.escape(e.getNumeroGuia()),
                CsvEscapeUtil.escape(e.getCedulaRemitente()),
                CsvEscapeUtil.escape(e.getCedulaDestinatario()),
                CsvEscapeUtil.escape(e.getCodigoSucursalOrigen()),
                CsvEscapeUtil.escape(e.getCodigoSucursalDestino()),
                CsvEscapeUtil.escape(e.getCodigoRuta()),
                CsvEscapeUtil.escape(e.getDescripcionPaquete()),
                String.valueOf(e.getPesoKg()),
                e.getTarifaBaseAplicada().toPlainString(),
                e.getPrecioPorKgAplicado().toPlainString(),
                e.getCostoTotal().toPlainString(),
                e.getEstadoActual().name(),
                DateTimeUtil.formatIso(e.getFechaRegistro()),
                CsvEscapeUtil.escape(e.getUsuarioRegistro()),
                historialEncoded.toString());
    }

    @Override
    public Envio deserialize(String line) throws PersistenceException {
        List<String> p = CsvEscapeUtil.split(line, '|');
        if (p.size() < 15) {
            throw new PersistenceException("Registro de envío corrupto o incompleto.");
        }
        try {
            List<MovimientoEnvio> historial = parseHistorial(p.get(14));
            return new Envio(
                    CsvEscapeUtil.unescape(p.get(0)),
                    CsvEscapeUtil.unescape(p.get(1)),
                    CsvEscapeUtil.unescape(p.get(2)),
                    CsvEscapeUtil.unescape(p.get(3)),
                    CsvEscapeUtil.unescape(p.get(4)),
                    CsvEscapeUtil.unescape(p.get(5)),
                    CsvEscapeUtil.unescape(p.get(6)),
                    Double.parseDouble(p.get(7)),
                    new BigDecimal(p.get(8)),
                    new BigDecimal(p.get(9)),
                    new BigDecimal(p.get(10)),
                    EstadoEnvio.fromString(p.get(11)),
                    DateTimeUtil.parseIso(p.get(12)),
                    CsvEscapeUtil.unescape(p.get(13)),
                    historial);
        } catch (IllegalArgumentException ex) {
            throw new PersistenceException("Error al interpretar un registro de envío.", ex);
        }
    }

    private List<MovimientoEnvio> parseHistorial(String raw) {
        List<MovimientoEnvio> list = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) {
            return list;
        }
        List<String> entries = CsvEscapeUtil.split(raw, '~');
        for (String entry : entries) {
            if (entry == null || entry.trim().isEmpty()) {
                continue;
            }
            List<String> fields = CsvEscapeUtil.split(entry, '^');
            if (fields.size() >= 4) {
                list.add(new MovimientoEnvio(
                        DateTimeUtil.parseIso(fields.get(0)),
                        EstadoEnvio.fromString(fields.get(1)),
                        CsvEscapeUtil.unescape(fields.get(2)),
                        CsvEscapeUtil.unescape(fields.get(3))));
            }
        }
        return list;
    }
}
