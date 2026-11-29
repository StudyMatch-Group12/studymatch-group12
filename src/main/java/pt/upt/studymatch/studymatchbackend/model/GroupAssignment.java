package pt.upt.studymatch.studymatchbackend.model;

import jakarta.persistence.*;

@Entity
@Table(
    name = "group_assignment",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"generation_id", "student_id"}
    )
)
public class GroupAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "generation_id", nullable = false)
    private GroupGeneration generation;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Estudante student;

    @Column(nullable = false)
    private int groupNumber;

    private Double meanScore;
    private Double scoreSpread;
    @Column(length = 4000)
    private String complementaryCompetencyIds;

    protected GroupAssignment() {}

    public GroupAssignment(GroupGeneration generation, Estudante student, int groupNumber) {
        this(generation, student, groupNumber, null, null, null);
    }

    public GroupAssignment(
            GroupGeneration generation,
            Estudante student,
            int groupNumber,
            Double meanScore,
            Double scoreSpread,
            String complementaryCompetencyIds) {
        this.generation = generation;
        this.student = student;
        this.groupNumber = groupNumber;
        this.meanScore = meanScore;
        this.scoreSpread = scoreSpread;
        this.complementaryCompetencyIds = complementaryCompetencyIds;
    }

    public Estudante getStudent() { return student; }
    public int getGroupNumber() { return groupNumber; }
    public Double getMeanScore() { return meanScore; }
    public Double getScoreSpread() { return scoreSpread; }
    public String getComplementaryCompetencyIds() { return complementaryCompetencyIds; }
}
