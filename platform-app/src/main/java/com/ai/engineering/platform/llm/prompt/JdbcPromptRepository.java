package com.ai.engineering.platform.llm.prompt;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.NotFoundException;
import javax.sql.DataSource;
import java.sql.*;
import java.time.OffsetDateTime;
import java.util.*;

@ApplicationScoped
public class JdbcPromptRepository implements PromptRepository {
    private final DataSource dataSource;
    public JdbcPromptRepository(DataSource dataSource) { this.dataSource=dataSource; }

    @Override public PromptTemplate create(CreatePromptRequest request) {
        UUID id=UUID.randomUUID();
        try(Connection c=dataSource.getConnection()) {
            c.setAutoCommit(false);
            try(PreparedStatement ps=c.prepareStatement(
                    "INSERT INTO prompt_templates(id,prompt_key,name,description) VALUES (?,?,?,?)")) {
                ps.setObject(1,id); ps.setString(2,request.promptKey()); ps.setString(3,request.name());
                ps.setString(4,request.description()); ps.executeUpdate();
            }
            insertVersion(c,id,1,request.systemPrompt(),request.userTemplate());
            c.commit();
            return new PromptTemplate(id,request.promptKey(),request.name(),request.description());
        } catch(SQLException e) { throw new IllegalStateException("Unable to create prompt",e); }
    }
    @Override public PromptVersion createVersion(UUID promptId, CreatePromptVersionRequest request) {
        try(Connection c=dataSource.getConnection()) {
            int version;
            try(PreparedStatement ps=c.prepareStatement("SELECT COALESCE(MAX(version),0)+1 FROM prompt_versions WHERE prompt_id=?")) {
                ps.setObject(1,promptId); try(ResultSet rs=ps.executeQuery()){rs.next();version=rs.getInt(1);}
            }
            UUID id=UUID.randomUUID();
            try(PreparedStatement ps=c.prepareStatement("""
                INSERT INTO prompt_versions(id,prompt_id,version,system_prompt,user_template,status)
                VALUES (?,?,?,?,?,'DRAFT')""")) {
                ps.setObject(1,id);ps.setObject(2,promptId);ps.setInt(3,version);
                ps.setString(4,request.systemPrompt());ps.setString(5,request.userTemplate());ps.executeUpdate();
            }
            return new PromptVersion(id,promptId,version,request.systemPrompt(),request.userTemplate(),"DRAFT",OffsetDateTime.now());
        } catch(SQLException e) { throw new IllegalStateException("Unable to create prompt version",e); }
    }
    private void insertVersion(Connection c, UUID promptId, int version, String system, String user) throws SQLException {
        try(PreparedStatement ps=c.prepareStatement("""
            INSERT INTO prompt_versions(id,prompt_id,version,system_prompt,user_template,status)
            VALUES (?,?,?,?,?,'DRAFT')""")) {
            ps.setObject(1,UUID.randomUUID());ps.setObject(2,promptId);ps.setInt(3,version);
            ps.setString(4,system);ps.setString(5,user);ps.executeUpdate();
        }
    }
    @Override public PromptVersion publish(UUID promptId,int version) {
        try(Connection c=dataSource.getConnection()) {
            c.setAutoCommit(false);
            try(PreparedStatement ps=c.prepareStatement("UPDATE prompt_versions SET status='ARCHIVED' WHERE prompt_id=? AND status='PUBLISHED'")) {
                ps.setObject(1,promptId);ps.executeUpdate();
            }
            try(PreparedStatement ps=c.prepareStatement("UPDATE prompt_versions SET status='PUBLISHED' WHERE prompt_id=? AND version=?")) {
                ps.setObject(1,promptId);ps.setInt(2,version);
                if(ps.executeUpdate()!=1) { c.rollback(); throw new NotFoundException("Prompt version not found"); }
            }
            c.commit();
            return versions(promptId).stream().filter(v->v.version()==version).findFirst().orElseThrow();
        } catch(SQLException e) { throw new IllegalStateException("Unable to publish prompt",e); }
    }
    @Override public PromptVersion findPublished(String key) {
        try(Connection c=dataSource.getConnection();PreparedStatement ps=c.prepareStatement("""
            SELECT v.id,v.prompt_id,v.version,v.system_prompt,v.user_template,v.status,v.created_at
            FROM prompt_versions v JOIN prompt_templates p ON p.id=v.prompt_id
            WHERE p.prompt_key=? AND v.status='PUBLISHED'""")) {
            ps.setString(1,key);try(ResultSet rs=ps.executeQuery()){if(!rs.next())throw new NotFoundException("Published prompt not found: "+key);return mapVersion(rs);}
        } catch(SQLException e){throw new IllegalStateException("Unable to read prompt",e);}
    }
    @Override public PromptVersion findVersion(String key,int version) {
        try(Connection c=dataSource.getConnection();PreparedStatement ps=c.prepareStatement("""
            SELECT v.id,v.prompt_id,v.version,v.system_prompt,v.user_template,v.status,v.created_at
            FROM prompt_versions v JOIN prompt_templates p ON p.id=v.prompt_id
            WHERE p.prompt_key=? AND v.version=? AND v.status IN ('PUBLISHED','ARCHIVED')""")) {
            ps.setString(1,key);ps.setInt(2,version);
            try(ResultSet rs=ps.executeQuery()){if(!rs.next())throw new NotFoundException("Published prompt version not found");return mapVersion(rs);}
        } catch(SQLException e){throw new IllegalStateException("Unable to read prompt version",e);}
    }
    @Override public List<PromptTemplate> list() {
        try(Connection c=dataSource.getConnection();PreparedStatement ps=c.prepareStatement("SELECT id,prompt_key,name,description FROM prompt_templates ORDER BY prompt_key");ResultSet rs=ps.executeQuery()) {
            List<PromptTemplate> out=new ArrayList<>();while(rs.next())out.add(new PromptTemplate(rs.getObject(1,UUID.class),rs.getString(2),rs.getString(3),rs.getString(4)));return out;
        }catch(SQLException e){throw new IllegalStateException(e);}
    }
    @Override public List<PromptVersion> versions(UUID promptId) {
        try(Connection c=dataSource.getConnection();PreparedStatement ps=c.prepareStatement("SELECT id,prompt_id,version,system_prompt,user_template,status,created_at FROM prompt_versions WHERE prompt_id=? ORDER BY version")) {
            ps.setObject(1,promptId);try(ResultSet rs=ps.executeQuery()){List<PromptVersion> out=new ArrayList<>();while(rs.next())out.add(mapVersion(rs));return out;}
        }catch(SQLException e){throw new IllegalStateException(e);}
    }
    private PromptVersion mapVersion(ResultSet rs)throws SQLException {
        return new PromptVersion(rs.getObject(1,UUID.class),rs.getObject(2,UUID.class),rs.getInt(3),rs.getString(4),rs.getString(5),rs.getString(6),rs.getObject(7,OffsetDateTime.class));
    }
    @Override public String render(String template,Map<String,String> variables) {
        String result=template;
        if(variables!=null) for(var entry:variables.entrySet())
            result=result.replace("{{"+entry.getKey()+"}}",entry.getValue()==null?"":entry.getValue());
        if(result.matches("(?s).*\\{\\{[^}]+}}.*")) throw new IllegalArgumentException("Prompt template contains unresolved variables");
        return result;
    }
}
