package analise_cartola.desempenho;

public enum ImpactoScout {
    POSITIVO, NEGATIVO, OUTROS;

    public static ImpactoScout porSigla(String sigla){
        if (sigla == null) {
            return OUTROS;
        }

        return switch (sigla) {
            case "G", "A", "FT", "FD", "FF", "FS", "PS",
                 "DS", "SG", "DE", "DP", "V" -> POSITIVO;

            case "FC", "GC", "CV", "CA", "GS",
                 "PP", "PC", "I" -> NEGATIVO;

            default -> OUTROS;
        };
    }


}
