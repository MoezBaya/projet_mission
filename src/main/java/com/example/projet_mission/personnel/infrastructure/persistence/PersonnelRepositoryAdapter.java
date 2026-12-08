package com.example.projet_mission.personnel.infrastructure.persistence;

import com.example.projet_mission.personnel.domain.model.Personnel;
import com.example.projet_mission.personnel.domain.port.PersonnelRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PersonnelRepositoryAdapter implements PersonnelRepository {

    private final PersonnelJpaRepository jpaRepository;
    private final PersonnelMapper mapper;

    public PersonnelRepositoryAdapter(PersonnelJpaRepository jpaRepository, PersonnelMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Personnel save(Personnel p) {
        return mapper.toDomain(jpaRepository.save(mapper.toJpaEntity(p)));
    }

    @Override
    public Optional<Personnel> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Personnel> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void delete(Personnel p) {
        jpaRepository.delete(mapper.toJpaEntity(p));
    }

    @Override
    public boolean existsByCin(Integer cin) { return jpaRepository.existsByCin(cin); }

    @Override
    public boolean existsByEmail(String email) { return jpaRepository.existsByEmail(email); }
}
