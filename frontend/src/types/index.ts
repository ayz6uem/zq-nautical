export interface Vessel {
  id: number;
  name: string;
  imoNumber?: string;
  mmsi?: string;
  vesselType: string;
  flag?: string;
  grossTonnage?: number;
  netTonnage?: number;
  lengthOverall?: number;
  beam?: number;
  draft?: number;
  yearBuilt?: number;
  classificationSociety?: string;
  status: string;
}

export interface CrewMember {
  id: number;
  vesselId: number;
  name: string;
  rank: string;
  certificateNo?: string;
  certificateExpiry?: string;
  nationality?: string;
  passportNo?: string;
  joinedDate?: string;
  status: string;
  isCertificateExpiring?: boolean;
}

export interface Voyage {
  id: number;
  vesselId: number;
  voyageNo: string;
  departurePort?: string;
  arrivalPort?: string;
  departureTime?: string;
  estimatedArrival?: string;
  actualArrival?: string;
  distance?: number;
  cargoType?: string;
  cargoWeight?: number;
  status: string;
  captainId?: number;
  vesselName?: string;
}

export interface Position {
  latitude: number;
  longitude: number;
  latitudeStr?: string;
  longitudeStr?: string;
}

export interface LogEntry {
  id: number;
  voyageId?: number;
  vesselId: number;
  entryDate: string;
  entryTime: string;
  entryType: string;
  position?: Position;
  course?: number;
  speed?: number;
  heading?: number;
  windDirection?: string;
  windForce?: number;
  seaState?: number;
  visibility?: string;
  barometricPressure?: number;
  temperature?: number;
  seaWaterTemperature?: number;
  weatherDescription?: string;
  engineRpm?: number;
  fuelConsumption?: number;
  cargoStatus?: string;
  safetyNotes?: string;
  abnormalEvents?: any[];
  recordedBy?: string;
  createdAt: string;
}

export interface PortCall {
  id: number;
  voyageId?: number;
  portName: string;
  portCode?: string;
  callType: string;
  arrivalTime?: string;
  departureTime?: string;
  cargoLoaded?: number;
  cargoDischarged?: number;
  bunkerQuantity?: number;
  portExpenses?: number;
  agentName?: string;
  status: string;
}

export interface SafetyEvent {
  id: number;
  vesselId?: number;
  voyageId?: number;
  eventType: string;
  description: string;
  severity: string;
  location?: Position;
  actions?: string;
  reportedBy?: string;
  reportedAt?: string;
  status: string;
}

export interface MaintenanceRecord {
  id: number;
  vesselId?: number;
  equipment?: any;
  maintenanceType: string;
  description: string;
  partsUsed?: any[];
  performedBy?: string;
  startedAt?: string;
  completedAt?: string;
  status: string;
}

export interface NoonReport {
  id: number;
  voyageId?: number;
  reportDate: string;
  position?: Position;
  course?: number;
  speed?: number;
  distanceMadeGood?: number;
  distanceToGo?: number;
  fuelConsumed?: number;
  fuelRemaining?: number;
  cargoStatus?: string;
  weatherSummary?: string;
  eta?: string;
  remarks?: string;
}

export interface Statistics {
  totalVessels: number;
  activeVessels: number;
  totalVoyages: number;
  activeVoyages: number;
  totalDistance: number;
  totalFuelConsumption: number;
  avgSpeed: number;
  safetyEventCount: number;
  maintenanceRecordCount: number;
  crewCount: number;
  portCallCount: number;
  monthlyDistance?: { month: string; distance: number }[];
  monthlyFuel?: { month: string; fuel: number }[];
  vesselTypeDistribution?: { type: string; count: number }[];
  safetyEventByType?: { type: string; count: number }[];
  portCallFrequency?: { port: string; count: number }[];
}

export interface LogTemplate {
  name: string;
  data: Partial<LogEntry>;
}
