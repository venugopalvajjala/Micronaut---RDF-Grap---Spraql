package com.realestate.service;

import com.realestate.model.Agent;
import com.realestate.repository.RdfRepository;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.List;
import java.util.Optional;

@Singleton
public class AgentService {

    @Inject
    private RdfRepository rdfRepository;

    public Agent createAgent(Agent agent) {
        rdfRepository.saveAgent(agent);
        return agent;
    }

    public Optional<Agent> getAgentById(String id) {
        return rdfRepository.findAgentById(id);
    }

    public List<Agent> getAllAgents() {
        return rdfRepository.findAllAgents();
    }

    public void updateAgent(String id, Agent agent) {
        agent.setId(id);
        rdfRepository.saveAgent(agent);
    }

    public void deleteAgent(String id) {
        rdfRepository.deleteAgent(id);
    }
}