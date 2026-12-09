package buralek.site.backend.contacts.infrastructure.persistent.adapter;

import buralek.site.backend.contacts.domain.model.Contact;
import buralek.site.backend.contacts.domain.port.ContactRepository;
import buralek.site.backend.contacts.infrastructure.persistent.entity.ContactEntity;
import buralek.site.backend.contacts.infrastructure.persistent.mapper.ContactEntityMapper;
import buralek.site.backend.contacts.infrastructure.persistent.repository.ContactJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implements the domain's {@link ContactRepository} port with Postgres.
 */
@Component
@RequiredArgsConstructor
public class ContactPersistentRepository implements ContactRepository {

    private final ContactJpaRepository contactJpaRepository;
    private final ContactEntityMapper contactEntityMapper;

    @Override
    @Transactional(readOnly = true)
    public List<Contact> findAll() {
        return contactJpaRepository.findAllByOrderBySortOrderAscIdAsc().stream()
                .map(contactEntityMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Contact> findById(String id) {
        return contactJpaRepository.findById(id).map(contactEntityMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(String id) {
        return contactJpaRepository.existsById(id);
    }

    @Override
    @Transactional
    public Contact save(Contact contact) {
        ContactEntity saved = contactJpaRepository.save(contactEntityMapper.toEntity(contact));
        return contactEntityMapper.toDomain(saved);
    }

    @Override
    @Transactional
    public void deleteById(String id) {
        contactJpaRepository.deleteById(id);
    }
}
