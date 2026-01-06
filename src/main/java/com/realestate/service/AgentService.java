package com.realestate.service;

import com.realestate.model.Agent;
import com.realestate.repository.RDFRepository;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.apache.jena.query.QuerySolution;
import org.apache.jena.query.ResultSet;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Singleton
public class AgentService {

    @Inject
    private RDFRepository rdfRepository;

    private static final String BASE_URI = "http://realestate.org/";

    public List<Agent> getAllAgents() {
        String query = "PREFIX : <" + BASE_URI + "> " +
                       "SELECT ?id ?name ?email ?phone WHERE { " +
                       "?agent a :Agent ; " +
                       ":id ?id ; " +
                       ":name ?name ; " +
                       ":email ?email ; " +
                       "OPTIONAL { ?agent :phone ?phone } " +
                       "}";

        ResultSet results = rdfRepository.executeQuery(query);
        List<Agent> agents = new ArrayList<>();
        while (results.hasNext()) {
            QuerySolution soln = results.nextSolution();
            Agent agent = new Agent();
            agent.setId(soln.getLiteral("id").getString());
            agent.setName(soln.getLiteral("name").getString());
            agent.setEmail(soln.getLiteral("email").getString());
            if (soln.contains("phone")) {
                agent.setPhone(soln.getLiteral("phone").getString());
            }
            agents.add(agent);
        }
        return agents;
    }

    public Optional<Agent> getAgentById(String id) {
        String query = "PREFIX : <" + BASE_URI + "> " +
                       "SELECT ?name ?email ?phone WHERE { " +
                       "<" + BASE_URI + "agent/" + id + "> a :Agent ; " +
                       ":name ?name ; " +
                       ":email ?email ; " +
                       "OPTIONAL { <" + BASE_URI + "agent/" + id + "> :phone ?phone } " +
                       "}";

        ResultSet results = rdfRepository.executeQuery(query);
        if (results.hasNext()) {
            QuerySolution soln = results.nextSolution();
            Agent agent = new Agent();
            agent.setId(id);
            agent.setName(soln.getLiteral("name").getString());
            agent.setEmail(soln.getLiteral("email").getString());
            if (soln.contains("phone")) {
                agent.setPhone(soln.getLiteral("phone").getString());
            }
            return Optional.of(agent);
        }
        return Optional.empty();
    }

    public Agent createAgent(Agent agent) {
        String insert = "PREFIX : <" + BASE_URI + "> " +
                        "INSERT DATA { " +
                        "<" + BASE_URI + "agent/" + agent.getId() + "> a :Agent ; " +
                        ":id \"" + agent.getId() + "\" ; " +
                        ":name \"" + agent.getName() + "\" ; " +
                        ":email \"" + agent.getEmail() + "\" ; " +
                        (agent.getPhone() != null ? ":phone \"" + agent.getPhone() + "\" ; " : "") +
                        "}";

        rdfRepository.executeUpdate(insert);
        return agent;
    }

    public boolean updateAgent(String id, Agent agent) {
        deleteAgent(id);
        createAgent(agent);
        return true;
    }

    public boolean deleteAgent(String id) {
        String delete = "PREFIX : <" + BASE_URI + "> " +
                        "DELETE WHERE { " +
                        "<" + BASE_URI + "agent/" + id + "> ?p ?o " +
                        "}";

        rdfRepository.executeUpdate(delete);
        return true;
    }
}