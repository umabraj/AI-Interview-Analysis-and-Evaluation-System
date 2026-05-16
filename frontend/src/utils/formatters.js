/**
 * Format an ISO instant string to a readable date.
 * @param {string} iso
 * @returns {string}
 */
export function formatDate(iso) {
  if (!iso) return '—';
  return new Date(iso).toLocaleDateString(undefined, { year: 'numeric', month: 'short', day: 'numeric' });
}

/**
 * Return a colour tone name based on a 0-100 score.
 * @param {number} score
 * @returns {'green'|'amber'|'red'}
 */
export function scoreTone(score) {
  if (score >= 70) return 'green';
  if (score >= 50) return 'amber';
  return 'red';
}
