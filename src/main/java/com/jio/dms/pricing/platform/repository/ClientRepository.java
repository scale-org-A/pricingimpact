package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.Client;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClientRepository extends MongoRepository<Client, String> {

  Optional<Client> findByClientIdAndClientAccessKey(String clientId, String clientSecret);

  Optional<Client> findByName(String name);

  Optional<Client> findByClientId(String header);
}
