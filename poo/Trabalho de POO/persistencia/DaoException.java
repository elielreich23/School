package persistencia;

/** Erro não verificado que mantém falhas JDBC fora da camada de apresentação. */
public class DaoException extends RuntimeException {
    public DaoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
