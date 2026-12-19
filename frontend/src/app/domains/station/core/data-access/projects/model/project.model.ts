import { BUILDINGS, BuildingId } from '@station/core/components/building/buildings-catalog';
import { ProjectDto } from './project.dto';

export type { ProjectState } from './project.dto';

/**
 * A served dossier whose `building_id` has been checked against the building
 * catalog.
 *
 * The one field that differs is spelled as a narrowing of the wire type rather
 * than a second field list, so a field added to the contract appears here
 * without being typed twice.
 *
 * Why the narrowing exists at all: `BuildingId` is a fact about our artwork,
 * and putting it straight on the contract would both couple the wire format to
 * the catalog and claim a guarantee TypeScript cannot make about data arriving
 * over HTTP — a response is an unchecked cast, so a served `"building_id":
 * "nope"` would satisfy the type and then draw nothing. {@link isDrawableProject}
 * is where the claim is actually earned, at the boundary.
 */
export type DrawableProjectDto = Omit<ProjectDto, 'building_id'> & { building_id: BuildingId };

/**
 * One facility's dossier as the app uses it: a drawable dossier plus its
 * `number`.
 *
 * The wire carries no number. {@link ProjectsApiService} generates it from the
 * facility's position among the drawable ones, so the dossiers run "01", "02",
 * … without gaps. A string because the leading zero is part of the name, not
 * formatting.
 *
 * Inserting or deleting a facility renumbers every facility after it: the
 * number names a position, not a facility.
 */
export type Project = DrawableProjectDto & { number: string };

/** The facilities, with the envelope and the unknown buildings gone. */
export interface ProjectsResponse {
  projects: Project[];
}

/**
 * Whether a served dossier names a structure the catalog can actually draw.
 *
 * A facility whose building is unknown is dropped at the boundary rather than
 * skipped by each consumer. That is what keeps the page from contradicting
 * itself: the head's `FACILITIES` count, the sector's `STRUCTURES STAKED` and
 * the structures on the map are all derived from this one list, so they cannot
 * disagree about how many there are. The alternative — passing it through and
 * filtering per consumer — is the same filter written in three places, and a
 * head reading `07` over six structures the first time one is missed.
 */
export function isDrawableProject(dto: ProjectDto): dto is DrawableProjectDto {
  return Object.hasOwn(BUILDINGS, dto.building_id);
}
