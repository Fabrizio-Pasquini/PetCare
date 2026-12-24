package it.uniroma2.petcare.model;

import it.uniroma2.petcare.enums.TipoUtente;
import java.util.Objects;

// Classe base astratta per gli utenti del sistema (Proprietario e GestoreStruttura)
public abstract class Utente {

    private static final String NAME_REGEX = "^[\\p{L} '\\-]+$";
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    private final String nome;
    private final String cognome;
    private final Indirizzo indirizzo;
    private final String telefono;
    private final String email;
    private final String password;
    private final TipoUtente tipo;

    protected Utente(String nome, String cognome, Indirizzo indirizzo, String telefono,
                     String email, String password, TipoUtente tipo) {
        if (nome == null || nome.trim().length() < 2 || !nome.trim().matches(NAME_REGEX)) {
            throw new IllegalArgumentException("Nome non valido.");
        }
        if (cognome == null || cognome.trim().length() < 2 || !cognome.trim().matches(NAME_REGEX)) {
            throw new IllegalArgumentException("Cognome non valido.");
        }
        if (indirizzo == null) {
            throw new IllegalArgumentException("L'indirizzo non può essere null.");
        }
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("Il telefono non può essere vuoto.");
        }
        if (email == null || !email.trim().matches(EMAIL_REGEX)) {
            throw new IllegalArgumentException("Formato email non valido.");
        }
        if (password == null || password.isBlank() || password.length() < 4) {
            throw new IllegalArgumentException("La password deve avere almeno 4 caratteri.");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("Il tipo di utente non può essere null.");
        }

        this.nome = nome.trim();
        this.cognome = cognome.trim();
        this.indirizzo = indirizzo;
        this.telefono = telefono.trim();
        this.email = email.trim().toLowerCase();
        this.password = password;
        this.tipo = tipo;
    }

    public String getNome() {
        return nome;
    }

    public String getCognome() {
        return cognome;
    }

    public String getCitta() {
        return indirizzo.getCitta();
    }

    public String getVia() {
        return indirizzo.getVia();
    }

    public String getTelefono() {
        return telefono;
    }

    public String getIndirizzoCompleto() {
        return indirizzo.getIndirizzoCompleto();
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public TipoUtente getTipo() {
        return tipo;
    }

    // L'identità di un utente è determinata in modo univoco dalla sua email (final per coerenza nelle sottoclassi)
    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Utente utente = (Utente) o;
        return Objects.equals(email, utente.email);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(email);
    }
}