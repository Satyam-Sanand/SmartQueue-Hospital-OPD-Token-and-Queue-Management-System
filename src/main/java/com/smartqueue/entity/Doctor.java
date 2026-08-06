package com.smartqueue.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "doctors")
@Getter
@Setter
@NoArgsConstructor
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "doctor_id")
    private Integer doctorId;

    // Many doctors belong to one department.
    // This replaces the manual "JOIN departments dep ON d.dept_id = dep.dept_id"
    // that DoctorDAO used to write by hand.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dept_id", nullable = false)
    private Department department;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "speciality", length = 100)
    private String speciality;

    @Column(name = "available")
    private boolean available = true;
}
