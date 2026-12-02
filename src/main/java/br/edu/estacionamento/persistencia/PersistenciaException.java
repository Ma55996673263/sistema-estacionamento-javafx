package br.edu.estacionamento.persistencia;

/**
 * Exceção lançada quando ocorre falha em operações de acesso ou persistência no banco de dados.
 */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String message) {
        super(message);
    }

    public PersistenciaException(String message, Throwable cause) {
        super(message, cause);
    }
}
