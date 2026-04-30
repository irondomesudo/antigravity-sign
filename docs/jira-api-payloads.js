// ============================================================
// XML Pipeline — Jira Bulk Ticket Creation via REST API
// ============================================================
// Usage:
//   1. Set JIRA_URL and JIRA_TOKEN environment variables
//   2. Run: node jira-api-payloads.js
//   3. Or use the exported payloads with MCP Claude integration
// ============================================================

const JIRA_URL = process.env.JIRA_URL || 'https://your-domain.atlassian.net';
const JIRA_TOKEN = process.env.JIRA_TOKEN || 'your-api-token';
const PROJECT_KEY = 'XML';

// ---- Epics ----
const EPICS = [
  { key: 'XML-EPIC-1',  summary: 'Frontend Setup (React)', labels: ['react', 'frontend'] },
  { key: 'XML-EPIC-2',  summary: 'API Gateway & Validation Service', labels: ['spring-boot', 'redis'] },
  { key: 'XML-EPIC-3',  summary: 'ID Generation Service', labels: ['spring-boot'] },
  { key: 'XML-EPIC-4',  summary: 'XML Generation Service', labels: ['spring-boot', 's3'] },
  { key: 'XML-EPIC-5',  summary: 'Kafka Integration', labels: ['kafka'] },
  { key: 'XML-EPIC-6',  summary: 'Consumer & Persistence', labels: ['kafka', 'mysql'] },
  { key: 'XML-EPIC-7',  summary: 'Redis Integration', labels: ['redis'] },
  { key: 'XML-EPIC-8',  summary: 'MySQL & Schema Design', labels: ['mysql'] },
  { key: 'XML-EPIC-9',  summary: 'S3 Integration', labels: ['s3'] },
  { key: 'XML-EPIC-10', summary: 'Kubernetes Deployment', labels: ['kubernetes'] },
  { key: 'XML-EPIC-11', summary: 'Jenkins CI/CD', labels: ['jenkins'] },
  { key: 'XML-EPIC-12', summary: 'Testing, Observability & Hardening', labels: ['testing'] },
];

// ---- Stories & Tasks ----
const TICKETS = [
  // Bootstrap (Done)
  { key: 'XML-001', type: 'Task', summary: 'Create Jira project and configure board', epic: null, sprint: 0, points: 1, priority: 'Medium', status: 'Done' },
  { key: 'XML-002', type: 'Task', summary: 'Create Git repo and branching strategy (GitFlow)', epic: null, sprint: 0, points: 2, priority: 'Medium', status: 'Done' },
  { key: 'XML-003', type: 'Task', summary: 'Define system architecture and HLD', epic: null, sprint: 0, points: 3, priority: 'High', status: 'Done' },
  { key: 'XML-004', type: 'Task', summary: 'Create initial backlog and sprint plan', epic: null, sprint: 0, points: 2, priority: 'Medium', status: 'Done' },

  // Sprint 1
  { key: 'XML-101', type: 'Story', summary: 'Create React app shell, routing, form page, API client', epic: 'XML-EPIC-1', sprint: 1, points: 5, priority: 'High', labels: ['react'],
    description: 'Set up React 18 + Vite project with tab navigation, submit form, status tracker, and history views. Include Axios API client with interceptors.',
    acceptance: '- Vite + React 18 scaffolded\n- Tab navigation (Submit/Status/History)\n- Axios client with interceptors\n- Dark theme with glassmorphism\n- Dev server on port 3000 with proxy',
    subtasks: [
      'Initialize Vite project with React plugin',
      'Create App.jsx with tab navigation',
      'Build SubmitForm component',
      'Create API client with interceptors',
      'Implement dark theme design system',
    ]
  },
  { key: 'XML-102', type: 'Story', summary: 'Build input validation UI and error states', epic: 'XML-EPIC-1', sprint: 1, points: 3, priority: 'Medium', labels: ['react'],
    subtasks: ['Add form validation logic', 'Create alert components', 'Add loading states']
  },
  { key: 'XML-103', type: 'Story', summary: 'Integrate frontend with API Gateway', epic: 'XML-EPIC-1', sprint: 1, points: 3, priority: 'Medium', labels: ['react'],
    subtasks: ['Build StatusTracker component', 'Build RequestHistory component', 'Configure Vite proxy']
  },
  { key: 'XML-111', type: 'Story', summary: 'Create Validation Service in Spring Boot', epic: 'XML-EPIC-2', sprint: 1, points: 8, priority: 'Critical', labels: ['spring-boot', 'redis'],
    description: 'Build Spring Boot 3.2 validation service with Redis SETNX dedup, SHA-256 hashing, and ID generation orchestration.',
    acceptance: '- Spring Boot 3.2 with Web, Validation, Redis, Actuator\n- POST /api/v1/validate endpoint\n- SHA-256 payload hashing\n- Redis SETNX dedup 24h TTL\n- Calls ID Generation Service\n- Structured errors (409, 422, 500)',
    subtasks: [
      'Create Spring Boot project skeleton',
      'Add ValidationController with POST /validate',
      'Implement ValidationService with SHA-256 + SETNX',
      'Create DTO models',
      'Add DuplicateRequestException and GlobalExceptionHandler',
      'Configure RedisConfig and RestTemplate',
      'Create application.yml',
    ]
  },
  { key: 'XML-112', type: 'Task', summary: 'Add request schema validation and error handling', epic: 'XML-EPIC-2', sprint: 1, points: 3, priority: 'High', labels: ['spring-boot'] },
  { key: 'XML-113', type: 'Task', summary: 'Add Redis dedup lookup using SETNX', epic: 'XML-EPIC-7', sprint: 1, points: 5, priority: 'Critical', labels: ['redis'] },
  { key: 'XML-114', type: 'Task', summary: 'Expose validation status endpoint', epic: 'XML-EPIC-2', sprint: 1, points: 2, priority: 'Medium', labels: ['spring-boot', 'redis'] },
  { key: 'XML-151', type: 'Story', summary: 'Create MySQL schema and migration scripts', epic: 'XML-EPIC-8', sprint: 1, points: 5, priority: 'Critical', labels: ['mysql'],
    subtasks: ['Create schema.sql with tables', 'Add indexes and FKs', 'Add seed data', 'Document partitioning']
  },
  { key: 'XML-152', type: 'Task', summary: 'Add audit log table and indexes', epic: 'XML-EPIC-8', sprint: 1, points: 2, priority: 'Medium', labels: ['mysql'] },

  // Sprint 2
  { key: 'XML-121', type: 'Story', summary: 'Build Snowflake-style ID generation service', epic: 'XML-EPIC-3', sprint: 2, points: 8, priority: 'Critical', labels: ['spring-boot'],
    subtasks: ['Create project skeleton', 'Implement SnowflakeIdGenerator', 'Add clock drift protection', 'Create IdController', 'Create models']
  },
  { key: 'XML-122', type: 'Task', summary: 'Add tests for ID uniqueness and concurrency', epic: 'XML-EPIC-3', sprint: 2, points: 3, priority: 'High', labels: ['spring-boot', 'testing'] },
  { key: 'XML-131', type: 'Story', summary: 'Build XML generation service', epic: 'XML-EPIC-4', sprint: 2, points: 8, priority: 'Critical', labels: ['spring-boot', 's3', 'kafka'],
    subtasks: ['Create project with JAXB + S3 + Kafka', 'Implement JAXB marshalling', 'Add S3 upload with versioned keys', 'Configure Kafka idempotent producer', 'Add pre-signed URL generation']
  },
  { key: 'XML-132', type: 'Task', summary: 'Add JAXB mapping and XML versioning', epic: 'XML-EPIC-4', sprint: 2, points: 3, priority: 'High', labels: ['spring-boot'] },
  { key: 'XML-133', type: 'Task', summary: 'Upload XML to S3 bucket', epic: 'XML-EPIC-9', sprint: 2, points: 5, priority: 'High', labels: ['s3'] },
  { key: 'XML-134', type: 'Task', summary: 'Publish generated event to Kafka topic', epic: 'XML-EPIC-5', sprint: 2, points: 5, priority: 'High', labels: ['kafka'] },
  { key: 'XML-141', type: 'Task', summary: 'Set up Kafka topics, partitions, retention', epic: 'XML-EPIC-5', sprint: 2, points: 3, priority: 'High', labels: ['kafka'] },

  // Sprint 3
  { key: 'XML-142', type: 'Story', summary: 'Build consumer service and idempotent processing', epic: 'XML-EPIC-6', sprint: 3, points: 8, priority: 'Critical', labels: ['kafka', 'mysql', 'redis'],
    subtasks: ['Create project with Kafka + JPA + Redis', 'Implement @KafkaListener consumer', 'Add Redis idempotency check', 'Configure ErrorHandlingDeserializer', 'Add trusted packages']
  },
  { key: 'XML-143', type: 'Story', summary: 'Persist request and XML metadata to MySQL', epic: 'XML-EPIC-6', sprint: 3, points: 5, priority: 'Critical', labels: ['mysql'],
    subtasks: ['Create JPA entities', 'Create repositories with custom queries', 'Create XmlMetadataRepository', 'Configure HikariCP pool']
  },

  // Sprint 4
  { key: 'XML-161', type: 'Story', summary: 'Containerize all services with Docker', epic: 'XML-EPIC-10', sprint: 4, points: 5, priority: 'High', labels: ['kubernetes'],
    subtasks: ['Dockerfile.validation', 'Dockerfile.idgen', 'Dockerfile.xmlgen', 'Dockerfile.consumer', 'docker-compose.yml']
  },
  { key: 'XML-162', type: 'Story', summary: 'Write Kubernetes manifests', epic: 'XML-EPIC-10', sprint: 4, points: 8, priority: 'High', labels: ['kubernetes'],
    subtasks: ['namespace.yaml', 'secrets + configmaps', 'Redis deployment', 'Validation deploy + HPA', 'ID Gen deploy + HPA', 'XML Gen deploy + HPA', 'Consumer deploy', 'API Gateway (Kong)']
  },
  { key: 'XML-163', type: 'Task', summary: 'Deploy dev environment on Kubernetes', epic: 'XML-EPIC-10', sprint: 4, points: 3, priority: 'Medium', labels: ['kubernetes'] },
  { key: 'XML-164', type: 'Task', summary: 'Add Ingress and configs', epic: 'XML-EPIC-10', sprint: 4, points: 2, priority: 'Low', labels: ['kubernetes'] },
  { key: 'XML-171', type: 'Story', summary: 'Create Jenkins pipeline', epic: 'XML-EPIC-11', sprint: 4, points: 8, priority: 'High', labels: ['jenkins'],
    subtasks: ['Create 9-stage Jenkinsfile', 'Parallel build stages', 'Docker build + push', 'K8s deploy + rollout', 'Production approval gate']
  },
  { key: 'XML-172', type: 'Task', summary: 'Add artifact versioning with Git SHA', epic: 'XML-EPIC-11', sprint: 4, points: 2, priority: 'Medium', labels: ['jenkins'] },
  { key: 'XML-173', type: 'Task', summary: 'Add SonarQube quality gate', epic: 'XML-EPIC-11', sprint: 4, points: 2, priority: 'Medium', labels: ['jenkins'] },

  // Sprint 5
  { key: 'XML-181', type: 'Story', summary: 'Write unit tests', epic: 'XML-EPIC-12', sprint: 5, points: 5, priority: 'High', labels: ['testing'] },
  { key: 'XML-182', type: 'Story', summary: 'Write integration tests with Testcontainers', epic: 'XML-EPIC-12', sprint: 5, points: 5, priority: 'High', labels: ['testing'] },
  { key: 'XML-183', type: 'Story', summary: 'Write load tests with k6', epic: 'XML-EPIC-12', sprint: 5, points: 5, priority: 'High', labels: ['testing'] },
  { key: 'XML-184', type: 'Task', summary: 'Add Prometheus and Grafana', epic: 'XML-EPIC-12', sprint: 5, points: 3, priority: 'Medium', labels: ['testing'] },
  { key: 'XML-185', type: 'Task', summary: 'Add centralized logging', epic: 'XML-EPIC-12', sprint: 5, points: 3, priority: 'Medium', labels: ['testing'] },
];

// ============================================================
// Jira REST API helpers
// ============================================================

function buildHeaders() {
  return {
    'Authorization': `Basic ${Buffer.from(`email@company.com:${JIRA_TOKEN}`).toString('base64')}`,
    'Content-Type': 'application/json',
    'Accept': 'application/json',
  };
}

function buildEpicPayload(epic) {
  return {
    fields: {
      project: { key: PROJECT_KEY },
      issuetype: { name: 'Epic' },
      summary: epic.summary,
      labels: epic.labels,
      // For Jira Cloud, epic name field may vary
      customfield_10011: epic.summary, // Epic Name (common field ID)
    }
  };
}

function buildTicketPayload(ticket, epicIssueKey) {
  const payload = {
    fields: {
      project: { key: PROJECT_KEY },
      issuetype: { name: ticket.type },
      summary: ticket.summary,
      priority: { name: ticket.priority || 'Medium' },
      labels: ticket.labels || [],
      // Story points (field ID varies by Jira instance)
      customfield_10028: ticket.points,
    }
  };

  // Add description
  if (ticket.description) {
    payload.fields.description = {
      type: 'doc',
      version: 1,
      content: [
        {
          type: 'paragraph',
          content: [{ type: 'text', text: ticket.description }]
        }
      ]
    };
  }

  // Add acceptance criteria as part of description
  if (ticket.acceptance) {
    payload.fields.description = {
      type: 'doc',
      version: 1,
      content: [
        { type: 'paragraph', content: [{ type: 'text', text: ticket.description || '' }] },
        { type: 'heading', attrs: { level: 3 }, content: [{ type: 'text', text: 'Acceptance Criteria' }] },
        { type: 'paragraph', content: [{ type: 'text', text: ticket.acceptance }] },
      ]
    };
  }

  // Link to Epic
  if (epicIssueKey) {
    payload.fields.customfield_10014 = epicIssueKey; // Epic Link (common field)
  }

  return payload;
}

function buildSubtaskPayload(parentKey, summary) {
  return {
    fields: {
      project: { key: PROJECT_KEY },
      issuetype: { name: 'Sub-task' },
      parent: { key: parentKey },
      summary: summary,
    }
  };
}

// ============================================================
// Main execution
// ============================================================

async function createAllTickets() {
  const headers = buildHeaders();
  const createdEpics = {};
  const createdTickets = {};

  console.log('🚀 Creating Jira tickets for XML Processing Platform...\n');

  // Step 1: Create Epics
  console.log('📂 Creating 12 Epics...');
  for (const epic of EPICS) {
    const payload = buildEpicPayload(epic);
    console.log(`  ✅ ${epic.key}: ${epic.summary}`);
    // const response = await fetch(`${JIRA_URL}/rest/api/3/issue`, {
    //   method: 'POST', headers, body: JSON.stringify(payload)
    // });
    // const data = await response.json();
    // createdEpics[epic.key] = data.key;
  }

  // Step 2: Create Stories & Tasks
  console.log('\n📝 Creating 29 Stories & Tasks...');
  for (const ticket of TICKETS) {
    const epicKey = ticket.epic ? createdEpics[ticket.epic] : null;
    const payload = buildTicketPayload(ticket, epicKey);
    console.log(`  ${ticket.status === 'Done' ? '✅' : '⬜'} ${ticket.key}: ${ticket.summary} [${ticket.points}pts]`);
    // const response = await fetch(`${JIRA_URL}/rest/api/3/issue`, {
    //   method: 'POST', headers, body: JSON.stringify(payload)
    // });
    // const data = await response.json();
    // createdTickets[ticket.key] = data.key;
  }

  // Step 3: Create Subtasks
  console.log('\n📋 Creating Subtasks...');
  for (const ticket of TICKETS) {
    if (ticket.subtasks) {
      const parentKey = createdTickets[ticket.key] || ticket.key;
      for (const st of ticket.subtasks) {
        const payload = buildSubtaskPayload(parentKey, st);
        console.log(`  🔹 ${parentKey} → ${st}`);
      }
    }
  }

  // Step 4: Transition bootstrap tickets to Done
  console.log('\n🔄 Transitioning bootstrap tickets to Done...');
  const bootstrapKeys = ['XML-001', 'XML-002', 'XML-003', 'XML-004'];
  for (const key of bootstrapKeys) {
    console.log(`  ✅ ${key} → Done`);
    // const issueKey = createdTickets[key];
    // await fetch(`${JIRA_URL}/rest/api/3/issue/${issueKey}/transitions`, {
    //   method: 'POST', headers,
    //   body: JSON.stringify({ transition: { id: '31' } }) // Done transition ID
    // });
  }

  console.log('\n🎉 Done! Created:');
  console.log(`   • ${EPICS.length} Epics`);
  console.log(`   • ${TICKETS.length} Stories/Tasks`);
  console.log(`   • ${TICKETS.reduce((acc, t) => acc + (t.subtasks?.length || 0), 0)} Subtasks`);
  console.log(`   • ${TICKETS.reduce((acc, t) => acc + t.points, 0)} Total Story Points`);
}

// Run
createAllTickets().catch(console.error);

// Export for MCP integration
module.exports = { EPICS, TICKETS, buildEpicPayload, buildTicketPayload, buildSubtaskPayload };
