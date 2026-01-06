package com.realestate.controller;

import com.realestate.model.Agent;
import com.realestate.service.AgentService;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.*;
import jakarta.inject.Inject;

import javax.validation.Valid;
import java.util.List;

@Controller("/agents")
public class AgentController {

    @Inject
    private AgentService agentService;

    @Get
    public List<Agent> getAllAgents() {
        return agentService.getAllAgents();
    }

    @Get("/{id}")
    public HttpResponse<Agent> getAgent(@PathVariable String id) {
        return agentService.getAgentById(id)
                .map(HttpResponse::ok)
                .orElse(HttpResponse.notFound());
    }

    @Post
    public HttpResponse<Agent> createAgent(@Body @Valid Agent agent) {
        Agent created = agentService.createAgent(agent);
        return HttpResponse.created(created);
    }

    @Put("/{id}")
    public HttpResponse<Void> updateAgent(@PathVariable String id, @Body @Valid Agent agent) {
        if (agentService.updateAgent(id, agent)) {
            return HttpResponse.ok();
        }
        return HttpResponse.notFound();
    }

    @Delete("/{id}")
    public HttpResponse<Void> deleteAgent(@PathVariable String id) {
        if (agentService.deleteAgent(id)) {
            return HttpResponse.ok();
        }
        return HttpResponse.notFound();
    }
}