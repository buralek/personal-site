import { httpResource } from '@angular/common/http';
import { computed, Service } from '@angular/core';

import { injectApiUrl } from '@app/core/config/app-config';

/** Single place the path is spelled: the service and its spec both read it. */
export const CVS_PATH = '/cvs';

/**
 * The owner's CV, a PDF the browser downloads by itself. The FE never reads
 * the file: it only links to it, and asks first whether there is one.
 */
@Service()
export class CvsApiService {
  /** Where the PDF is. The backend serves it as an attachment, so a plain link downloads it. */
  readonly downloadUrl = injectApiUrl(CVS_PATH);

  /**
   * `HEAD` answers whether the CV exists without sending the file. `text`,
   * because the answer has no body to parse as JSON.
   */
  private readonly resource = httpResource.text(() => ({
    url: this.downloadUrl,
    method: 'HEAD',
  }));

  /**
   * Whether there is a CV to download. `false` while the answer is open, and
   * after any failure: a missing CV and an unreachable backend both leave
   * nothing to link to.
   */
  readonly exists = computed(() => this.resource.status() === 'resolved');
}
