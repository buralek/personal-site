import { ProjectsResponse } from '../model/project.model';

/**
 * Stand-in payload for `/projects` until a backend serves the route.
 *
 * Typed as the validated {@link ProjectsResponse} rather than the wire DTO,
 * which is the one place that narrower type is worth having: this file is
 * TypeScript we control, so a mistyped `building_id` fails the build here
 * instead of quietly costing a facility on the map. A `Project` is a `ProjectDto`,
 * so this is still a valid body for the interceptor to answer with.
 *
 * Seven facilities, ordered by `number` so the list reads in the order a
 * reader numbers the colony. Nothing depends on that order — the map places
 * each structure by `building_id`, and the cards are drawn from the same list
 * the map is.
 *
 * Years are the facility's own, and the two archived ones are closed ranges:
 * an archived facility that claimed to be running now is the one thing on a
 * card that could mislead. A facility still running has `year_to: null`, and
 * the view renders the arrow.
 */
export const MOCK_PROJECTS: ProjectsResponse = {
  projects: [
    {
      url: 'mobile-ss7-protocol',
      number: '01',
      building_id: 'signal-relay-tower',
      facility_type: 'SIGNAL RELAY TOWER · TYPE-T',
      short_label: 'SS7 RELAY TOWER',
      name: 'Mobile SS7 Protocol',
      state: 'LIVE',
      summary:
        'Signaling backbone for mobile operators — SS7 stacks routing call setup and SMS across the core network.',
      year_from: 2013,
      year_to: 2015,
      company: 'Mera NN (Orion Innovation)',
      position: 'Java Engineer',
      stack: ['Java', 'SS7', 'SCTP', 'Unix'],
    },
    {
      url: 'order-entry',
      number: '02',
      building_id: 'order-entry-needle',
      facility_type: 'ORDER-ENTRY SPIRE · TYPE-O',
      short_label: 'ORDER ENTRY SPIRE',
      name: 'Order Entry · Mobile Operators',
      state: 'LIVE',
      summary:
        'Order intake and provisioning for mobile operators — a deck control floor capturing, validating, and dispatching new service requests into the core.',
      year_from: 2015,
      year_to: 2020,
      company: 'Netcracker',
      position: 'Senior Java Engineer',
      stack: [
        'Java',
        'Spring',
        'Hibernate',
        'REST API',
        'PostgreSQL',
        'MongoDB',
        'Kubernetes',
        'Redis',
        'RabbitMQ',
      ],
    },
    {
      url: 'bank-cards-delivery',
      number: '03',
      building_id: 'cards-vault-garage',
      facility_type: 'ARMORED VAULT GARAGE · TYPE-V',
      short_label: 'CARDS VAULT',
      name: 'Bank Cards Delivery Mgmt',
      state: 'ARCHIVED',
      summary:
        'Issuance and delivery management for bank cards — from personalization through secure courier logistics to the customer.',
      year_from: 2020,
      year_to: 2021,
      company: 'Andersen Lab',
      position: 'Lead Java Engineer',
      stack: ['Java', 'Spring', 'Hibernate', 'Kafka', 'Docker', 'PostgreSQL'],
    },
    {
      url: 'grocery-warehouse-automation',
      number: '04',
      building_id: 'warehouse',
      facility_type: 'ROBOTIC PICK HOUSE · TYPE-W',
      short_label: 'AUTOMATION WAREHOUSE',
      name: 'Automated Grocery Warehouse',
      state: 'LIVE',
      summary: 'Robotics and conveyor control for an automated grocery warehouse.',
      year_from: 2021,
      year_to: 2024,
      company: 'Picnic',
      position: 'Senior Full-stack Engineer',
      stack: [
        'Java',
        'Spring',
        'Angular',
        'PostgreSQL',
        'jOOQ',
        'RabbitMQ',
        'Python',
        'AWS',
        'Selenium',
        'Cucumber',
      ],
    },
    {
      url: 'energy-management',
      number: '05',
      building_id: 'energy-management-system',
      facility_type: 'ENERGY PLAZA · TYPE-E',
      short_label: 'ENERGY SYSTEM',
      name: 'Energy Management',
      state: 'LIVE',
      summary:
        'Energy management across storage, solar, and charging — balancing a BESS / PV / EV in real time.',
      year_from: 2024,
      year_to: 2026,
      company: 'Ampowr',
      position: 'Senior/Lead Java Engineer',
      stack: [
        'Java',
        'Spring',
        'TimescaleDB',
        'RabbitMQ',
        'Redis',
        'Google Cloud',
        'Grafana',
        'Testcontainers',
        'Modbus',
      ],
    },
    {
      url: 'seabed-survey',
      number: '06',
      building_id: 'geodesic-survey-vessel',
      facility_type: 'SURVEY VESSEL · TYPE-G',
      short_label: 'SURVEY VESSEL',
      name: 'Geotechnical Seabed Survey',
      state: 'LIVE',
      summary: 'Topaz — sample and sample test management on board a geotechnical research vessel.',
      year_from: 2026,
      year_to: null,
      company: 'Fugro',
      position: 'Senior Full-stack Engineer',
      stack: [
        'Java',
        'Claude Code',
        'Spring',
        'Hibernate',
        'MSSQL',
        'AWS',
        'Kubernetes',
        'Rancher',
        'Kafka',
      ],
    },
    {
      url: 'personal-site',
      number: '07',
      building_id: 'main-glass-dome',
      facility_type: 'GEODESIC GLASS DOME · TYPE-H',
      short_label: 'PERSONAL SITE STATION',
      name: 'Haarlem Station · Personal Site',
      state: 'SHIPPING',
      summary:
        'My personal site — a hand-built portfolio in the Atomic Age style, where every past project is a building on the map.',
      year_from: 2026,
      year_to: null,
      company: 'Personal',
      position: 'Senior Software Engineer',
      stack: [
        'Java',
        'Angular',
        'Claude Code',
        'Kubernetes',
        'Helm',
        'Hibernates',
        'PostgreSQL',
        'Grafana',
        'Kafka',
      ],
    },
  ],
};
