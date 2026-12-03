package servicios;

/** Contrato de los documentos escolares que se pueden imprimir. */
// INTERFAZ: Boleta y Constancia la implementan, cada una con su propio formato.
public interface Imprimible {

    /** @return el documento listo para imprimirse, con su propio formato */
    String formatearImpresion();
}
