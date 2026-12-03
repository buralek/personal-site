package buralek.site.backend.contacts.infrastructure.persistent.adapter;

import buralek.site.backend.contacts.domain.model.Contact;
import buralek.site.backend.contacts.domain.port.ContactRepository;
import buralek.site.backend.contacts.infrastructure.persistent.mapper.ContactEntityMapper;
import buralek.site.backend.contacts.infrastructure.persistent.repository.ContactJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
        return contactJpaRepository.findAllByOrderBySortOrderAsc().stream()
                .map(contactEntityMapper::toDomain)
                .toList();
    }
}
