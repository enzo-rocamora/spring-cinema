package fr.rocamora.barrali.gestioncinema.entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.Date;

@Entity
@NoArgsConstructor
@Getter
@Setter
@ToString
public class Session {
    @EmbeddedId
    private SessionId id;

    public Session(Movie movie, Hall hall, Date date) {
        this.id = new SessionId(movie, hall, date);
    }

    @Embeddable
    @EqualsAndHashCode
    @Getter
    @Setter
    public static class SessionId implements Serializable {
        @ManyToOne
        @JoinColumn(name = "movie_id")
        private Movie movie;

        @ManyToOne
        @JoinColumn(name = "hall_id")
        private Hall hall;

        @Temporal(TemporalType.TIMESTAMP)
        private Date date;

        public SessionId() {
        }

        public SessionId(Movie movie, Hall hall, Date date) {
            this.movie = movie;
            this.hall = hall;
            this.date = date;
        }

        // Getters and setters
    }

    // Convenience methods
    public Movie getMovie() {
        return id != null ? id.getMovie() : null;
    }

    public Hall getHall() {
        return id != null ? id.getHall() : null;
    }

    public Date getDate() {
        return id != null ? id.getDate() : null;
    }

    public void setMovie(Movie movie) {
        if (this.id == null) {
            this.id = new SessionId();
        }
        this.id.setMovie(movie);
    }

    public void setHall(Hall hall) {
        if (this.id == null) {
            this.id = new SessionId();
        }
        this.id.setHall(hall);
    }

    public void setDate(Date date) {
        if (this.id == null) {
            this.id = new SessionId();
        }
        this.id.setDate(date);
    }
}