package com.ai.engineering.platform.llm.usage;

import jakarta.enterprise.context.ApplicationScoped;
import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

@ApplicationScoped
public class JdbcLlmUsageRepository implements LlmUsageRepository {
    private final DataSource dataSource;
    public JdbcLlmUsageRepository(DataSource dataSource){this.dataSource=dataSource;}
    @Override public void save(LlmUsageRecord r){
        try(Connection c=dataSource.getConnection();PreparedStatement ps=c.prepareStatement("""
            INSERT INTO llm_usage_records(id,provider,model,input_tokens,output_tokens,estimated_cost_usd,
                latency_ms,status,prompt_key)
            VALUES (?,?,?,?,?,?,?,?,?)""")){
            ps.setObject(1,r.id());ps.setString(2,r.provider());ps.setString(3,r.model());
            ps.setInt(4,r.inputTokens());ps.setInt(5,r.outputTokens());ps.setBigDecimal(6,java.math.BigDecimal.valueOf(r.estimatedCostUsd()));
            ps.setLong(7,r.latencyMs());ps.setString(8,r.status());ps.setString(9,r.promptKey());ps.executeUpdate();
        }catch(SQLException e){throw new IllegalStateException("Unable to persist LLM usage",e);}
    }
    @Override public List<LlmUsageRecord> recent(int limit){
        try(Connection c=dataSource.getConnection();PreparedStatement ps=c.prepareStatement("""
            SELECT id,provider,model,input_tokens,output_tokens,estimated_cost_usd,latency_ms,status,prompt_key
            FROM llm_usage_records ORDER BY created_at DESC LIMIT ?""")){
            ps.setInt(1,limit);try(ResultSet rs=ps.executeQuery()){List<LlmUsageRecord> out=new ArrayList<>();while(rs.next())
                out.add(new LlmUsageRecord(rs.getObject(1,UUID.class),rs.getString(2),rs.getString(3),rs.getInt(4),rs.getInt(5),rs.getBigDecimal(6).doubleValue(),rs.getLong(7),rs.getString(8),rs.getString(9)));return out;}
        }catch(SQLException e){throw new IllegalStateException(e);}
    }
}
