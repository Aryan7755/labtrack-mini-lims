package com.labtrack.dao;

import com.labtrack.model.*;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.*;
import java.sql.*;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class DaoTest {
    @Container static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8");
    static Connection c;

    @BeforeAll static void init() throws Exception {
        Flyway.configure().dataSource(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword())
            .locations("classpath:db/migration").load().migrate();
        c = DriverManager.getConnection(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword());
    }
    @AfterAll static void close() throws Exception { c.close(); }

    @Test void findsSeededUser() throws Exception {
        User u = new UserDAO().findByUsername(c, "analyst1").orElseThrow();
        assertEquals(Role.ANALYST, u.getRole());
    }
    @Test void insertsAndFindsSample() throws Exception {
        SampleDAO dao = new SampleDAO();
        Sample s = new Sample();
        s.setSampleCode("LT-TEST-0001"); s.setMaterial("Paracetamol"); s.setBatchNo("B1");
        s.setReceivedAt(LocalDateTime.now()); s.setStatus(SampleStatus.RECEIVED); s.setCreatedBy(1L);
        long id = dao.insert(c, s);
        assertEquals("LT-TEST-0001", dao.findById(c, id).orElseThrow().getSampleCode());
        dao.updateStatus(c, id, SampleStatus.IN_TESTING);
        assertEquals(SampleStatus.IN_TESTING, dao.findById(c, id).orElseThrow().getStatus());
        assertTrue(dao.count(c, "Parac", null) >= 1);
    }
}
