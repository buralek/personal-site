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
      state: 'ARCHIVED',
      state_note: 'SIGNALING BACKBONE',
      summary:
        'Signaling backbone for mobile operators — SS7 / SIGTRAN stacks routing call setup and SMS across the core network.',
      year_from: 2017,
      year_to: 2022,
      team: 'TELECOM CORE',
      stack: ['C', 'SS7', 'SIGTRAN', 'SCTP', 'LINUX'],
    },
    {
      url: 'order-entry',
      number: '02',
      building_id: 'order-entry-needle',
      facility_type: 'ORDER-ENTRY SPIRE · TYPE-O',
      short_label: 'ORDER ENTRY SPIRE',
      name: 'Order Entry · Mobile Operators',
      state: 'LIVE',
      state_note: 'INTAKE & PROVISIONING',
      summary:
        'Order intake and provisioning for mobile operators — a saucer-deck control floor capturing, validating, and dispatching new service requests into the core.',
      year_from: 2019,
      year_to: null,
      team: 'TEAM OF 5',
      stack: ['JAVA', 'KAFKA', 'REST', 'ORACLE'],
    },
    {
      url: 'bank-cards-delivery',
      number: '03',
      building_id: 'cards-vault-garage',
      facility_type: 'ARMORED VAULT GARAGE · TYPE-V',
      short_label: 'CARDS VAULT',
      name: 'Bank Cards Delivery Mgmt',
      state: 'ARCHIVED',
      state_note: 'ISSUANCE & LOGISTICS',
      summary:
        'Issuance and delivery management for bank cards — from personalization through secure courier logistics to the customer.',
      year_from: 2021,
      year_to: 2022,
      team: 'TEAM OF 4',
      stack: ['.NET', 'SQL', 'REST', 'AZURE'],
    },
    {
      url: 'grocery-warehouse-automation',
      number: '04',
      building_id: 'warehouse',
      facility_type: 'ROBOTIC PICK HOUSE · TYPE-W',
      short_label: 'AUTOMATION WAREHOUSE',
      name: 'Automated Grocery Warehouse',
      state: 'LIVE',
      state_note: 'ROBOTICS & CONVEYORS',
      summary:
        'Robotics and conveyor control for an automated grocery warehouse — picking, palletizing, and AGV orchestration on the floor.',
      year_from: 2022,
      year_to: null,
      team: 'TEAM OF 6',
      stack: ['GO', 'ROS', 'MQTT', 'K8s'],
    },
    {
      url: 'energy-management',
      number: '05',
      building_id: 'energy-management-system',
      facility_type: 'ENERGY PLAZA · TYPE-E',
      short_label: 'ENERGY SYSTEM',
      name: 'Energy Management',
      state: 'LIVE',
      state_note: 'BESS / PV / EV',
      summary:
        'Energy management across storage, solar, and charging — balancing a BESS / PV / EV microgrid in real time.',
      year_from: 2024,
      year_to: null,
      team: 'TEAM OF 3',
      stack: ['PYTHON', 'MODBUS', 'MQTT', 'TS'],
    },
    {
      url: 'seabed-survey',
      number: '06',
      building_id: 'geodesic-survey-vessel',
      facility_type: 'SURVEY VESSEL · TYPE-G',
      short_label: 'SURVEY VESSEL',
      name: 'Geotechnical Seabed Survey',
      state: 'SHIPPING',
      state_note: 'SHIP-MOUNTED',
      summary:
        'Ship-mounted geotechnical seabed survey — coring, sonar sounding, and sample logging from a research vessel.',
      year_from: 2025,
      year_to: null,
      team: 'FIELD CREW',
      stack: ['C++', 'QT', 'ROS', 'PYTHON'],
    },
    {
      url: 'personal-site',
      number: '07',
      building_id: 'main-glass-dome',
      facility_type: 'GEODESIC GLASS DOME · TYPE-H',
      short_label: 'PERSONAL SITE STATION',
      name: 'Haarlem Station · Personal Site',
      state: 'SHIPPING',
      state_note: 'PORTFOLIO & PRESENCE',
      summary:
        'My personal site — a hand-built portfolio and writing room under one glowing geodesic shell, drawn to scale in the station idiom.',
      year_from: 2026,
      year_to: null,
      team: 'SOLO',
      stack: ['HTML', 'CSS', 'SVG', 'JS'],
    },
  ],
};
