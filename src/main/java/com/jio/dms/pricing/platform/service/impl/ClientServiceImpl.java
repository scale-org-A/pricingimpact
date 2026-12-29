package com.jio.dms.pricing.platform.service.impl;

import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.model.ClientRequestDTO;
import com.jio.dms.pricing.platform.model.ClientResponseDTO;
import com.jio.dms.pricing.platform.repository.ClientRepository;
import com.jio.dms.pricing.platform.repository.model.Client;
import com.jio.dms.pricing.platform.service.ClientService;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientServiceImpl implements ClientService<ClientRequestDTO, ClientResponseDTO> {

  @Autowired private ClientRepository clientRepository;

  @Transactional
  @Override
  public ClientResponseDTO onboard(ClientRequestDTO request) throws OperationFailedException {

    if (clientRepository.findByName(request.getName()).isEmpty()) {
      String clientId = String.join("-", request.getName(), RandomStringUtils.randomNumeric(4));
      String accessKey = RandomStringUtils.randomAlphanumeric(15);
      Client client =
          Client.builder()
              .id(clientId)
              .clientId(clientId)
              .clientAccessKey(accessKey)
              .name(request.getName())
              .build();
      clientRepository.save(client);
      return ClientResponseDTO.builder().clientId(clientId).clientAPIKey(accessKey).build();
    } else {
      throw new OperationFailedException("Client name already present");
    }
  }
}
