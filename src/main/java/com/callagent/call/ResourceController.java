package com.callagent.call;

import com.callagent.persistence.entity.*;
import com.callagent.persistence.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequiredArgsConstructor
public class ResourceController {

    private final SpecializationRepository specRepo;
    private final ServiceRepository serviceRepo;
    private final StaffRepository staffRepo;
    private final ClientRepository clientRepo;
    private final VoiceAgentRepository voiceAgentRepo;
    private final CampaignRepository campaignRepo;
    private final TeamMemberRepository teamMemberRepo;
    private final ScenarioRepository scenarioRepo;

    // ── Specializations ──
    @GetMapping("/api/specializations")
    public List<SpecializationEntity> getSpecializations() { return specRepo.findAll(); }
    @PostMapping("/api/specializations")
    public ResponseEntity<SpecializationEntity> createSpecialization(@RequestBody SpecializationEntity s) {
        return ResponseEntity.status(201).body(specRepo.save(s));
    }

    // ── Services ──
    @GetMapping("/api/services")
    public List<ServiceEntity> getServices(@RequestParam(required = false) String specializationId) {
        return specializationId != null ? serviceRepo.findBySpecializationId(specializationId) : serviceRepo.findAll();
    }
    @GetMapping("/api/services/{id}")
    public ResponseEntity<ServiceEntity> getServiceById(@PathVariable String id) {
        return serviceRepo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping("/api/services")
    public ResponseEntity<ServiceEntity> createService(@RequestBody ServiceEntity s) {
        return ResponseEntity.status(201).body(serviceRepo.save(s));
    }

    // ── Staff ──
    @GetMapping("/api/staff")
    public List<StaffEntity> getStaff() { return staffRepo.findAll(); }
    @PostMapping("/api/staff")
    public ResponseEntity<StaffEntity> createStaff(@RequestBody StaffEntity s) {
        return ResponseEntity.status(201).body(staffRepo.save(s));
    }

    // ── Clients ──
    @GetMapping("/api/clients/search")
    public ResponseEntity<?> searchClient(@RequestParam String phone) {
        return clientRepo.findByPhone(phone).map(c -> ResponseEntity.ok((Object) c))
                .orElse(ResponseEntity.notFound().build());
    }
    @PostMapping("/api/clients")
    public ResponseEntity<ClientEntity> createClient(@RequestBody ClientEntity c) {
        return ResponseEntity.status(201).body(clientRepo.save(c));
    }

    // ── Voice Agents ──
    @GetMapping("/api/voice-agents")
    public List<VoiceAgentEntity> getVoiceAgents() { return voiceAgentRepo.findAll(); }
    @GetMapping("/api/voice-agents/{id}")
    public ResponseEntity<VoiceAgentEntity> getVoiceAgent(@PathVariable String id) {
        return voiceAgentRepo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping("/api/voice-agents")
    public ResponseEntity<VoiceAgentEntity> createVoiceAgent(@RequestBody VoiceAgentEntity a) {
        return ResponseEntity.status(201).body(voiceAgentRepo.save(a));
    }
    @PutMapping("/api/voice-agents/{id}")
    public ResponseEntity<VoiceAgentEntity> updateVoiceAgent(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return voiceAgentRepo.findById(id).map(a -> {
            if (body.containsKey("name")) a.setName((String) body.get("name"));
            if (body.containsKey("status")) a.setStatus((String) body.get("status"));
            if (body.containsKey("isLive")) a.setIsLive((Boolean) body.get("isLive"));
            return ResponseEntity.ok(voiceAgentRepo.save(a));
        }).orElse(ResponseEntity.notFound().build());
    }

    // ── Campaigns ──
    @GetMapping("/api/campaigns")
    public List<CampaignEntity> getCampaigns() { return campaignRepo.findAll(); }
    @GetMapping("/api/campaigns/{id}")
    public ResponseEntity<CampaignEntity> getCampaign(@PathVariable String id) {
        return campaignRepo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping("/api/campaigns")
    public ResponseEntity<CampaignEntity> createCampaign(@RequestBody CampaignEntity c) {
        return ResponseEntity.status(201).body(campaignRepo.save(c));
    }
    @PutMapping("/api/campaigns/{id}")
    public ResponseEntity<CampaignEntity> updateCampaign(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return campaignRepo.findById(id).map(c -> {
            if (body.containsKey("name")) c.setName((String) body.get("name"));
            if (body.containsKey("status")) c.setStatus((String) body.get("status"));
            return ResponseEntity.ok(campaignRepo.save(c));
        }).orElse(ResponseEntity.notFound().build());
    }

    // ── Team Members ──
    @GetMapping("/api/team-members")
    public List<Map<String, Object>> getTeamMembers() {
        return teamMemberRepo.findAll().stream().map(m -> {
            Map<String, Object> safe = new HashMap<>();
            safe.put("id", m.getId()); safe.put("name", m.getName()); safe.put("email", m.getEmail());
            safe.put("role", m.getRole()); safe.put("status", m.getStatus());
            safe.put("lastActive", m.getLastActive()); safe.put("joinedAt", m.getJoinedAt());
            return safe;
        }).toList();
    }
    @PostMapping("/api/team-members")
    public ResponseEntity<?> createTeamMember(@RequestBody Map<String, String> body) {
        if (teamMemberRepo.findByEmail(body.get("email")).isPresent()) {
            return ResponseEntity.status(409).body(Map.of("message", "A member with this email already exists"));
        }
        TeamMemberEntity m = TeamMemberEntity.builder().name(body.get("name")).email(body.get("email"))
                .password(org.springframework.security.crypto.bcrypt.BCrypt.hashpw(body.get("password"), org.springframework.security.crypto.bcrypt.BCrypt.gensalt()))
                .role(body.getOrDefault("role", "viewer")).status("active").build();
        m = teamMemberRepo.save(m);
        return ResponseEntity.status(201).body(Map.of("id", m.getId(), "name", m.getName(), "email", m.getEmail()));
    }
    @PutMapping("/api/team-members/{id}")
    public ResponseEntity<?> updateTeamMember(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return teamMemberRepo.findById(id).map(m -> {
            if (body.containsKey("name")) m.setName((String) body.get("name"));
            if (body.containsKey("role")) m.setRole((String) body.get("role"));
            if (body.containsKey("status")) m.setStatus((String) body.get("status"));
            return ResponseEntity.ok((Object) teamMemberRepo.save(m));
        }).orElse(ResponseEntity.notFound().build());
    }

    // ── Scenarios ──
    @GetMapping("/api/scenarios")
    public List<ScenarioEntity> getScenarios() { return scenarioRepo.findAll(); }
    @PostMapping("/api/scenarios")
    public ResponseEntity<ScenarioEntity> createScenario(@RequestBody ScenarioEntity s) {
        return ResponseEntity.status(201).body(scenarioRepo.save(s));
    }
    @PutMapping("/api/scenarios/{id}")
    public ResponseEntity<ScenarioEntity> updateScenario(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return scenarioRepo.findById(id).map(s -> {
            if (body.containsKey("name")) s.setName((String) body.get("name"));
            if (body.containsKey("description")) s.setDescription((String) body.get("description"));
            if (body.containsKey("action")) s.setAction((String) body.get("action"));
            if (body.containsKey("status")) s.setStatus((String) body.get("status"));
            return ResponseEntity.ok(scenarioRepo.save(s));
        }).orElse(ResponseEntity.notFound().build());
    }
    @DeleteMapping("/api/scenarios/{id}")
    public ResponseEntity<?> deleteScenario(@PathVariable String id) {
        if (!scenarioRepo.existsById(id)) return ResponseEntity.notFound().build();
        scenarioRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    @PostMapping("/api/simulate")
    public Map<String, Object> simulate(@RequestBody Map<String, Object> body) {
        String msg = (String) body.get("customerMessage");
        List<ScenarioEntity> scenarios = scenarioRepo.findAll();
        ScenarioEntity matched = scenarios.stream().filter(s -> s.getTriggerKeywords().stream()
                .anyMatch(kw -> msg != null && msg.toLowerCase().contains(kw.toLowerCase()))).findFirst().orElse(null);
        String response = matched != null
                ? "I understand you're asking about " + matched.getName().toLowerCase() + ". " + matched.getAction()
                : "I'd be happy to help you with your inquiry. Let me connect you with the appropriate specialist.";
        Map<String, Object> result = new HashMap<>();
        result.put("matchedScenario", matched); result.put("agentResponse", response);
        result.put("confidence", matched != null ? 0.85 : 0.3);
        return result;
    }
}
