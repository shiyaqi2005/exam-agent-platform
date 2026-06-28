package com.examagent.agent.repository;

import com.examagent.agent.entity.AgentExecutionLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgentExecutionLogRepository extends JpaRepository<AgentExecutionLog, Long> {
}
