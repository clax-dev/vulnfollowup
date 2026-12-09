// Separa el vector CVSS ("CVSS:3.1/AV:N/AC:L/...") en sus métricas y las explica en español.
const METRICS: Record<string, string> = {
  AV: 'Vector de ataque',
  AC: 'Complejidad',
  AT: 'Requisitos de ataque',
  PR: 'Privilegios necesarios',
  UI: 'Interacción del usuario',
  S: 'Alcance',
  C: 'Confidencialidad',
  I: 'Integridad',
  A: 'Disponibilidad',
  VC: 'Confidencialidad (sistema)',
  VI: 'Integridad (sistema)',
  VA: 'Disponibilidad (sistema)',
  SC: 'Confidencialidad (otros)',
  SI: 'Integridad (otros)',
  SA: 'Disponibilidad (otros)',
};

export function CvssVector({ vector }: { vector: string }): React.JSX.Element {
  const parts = vector.split('/').slice(1); // quita el "CVSS:3.1" del principio
  return (
    <div>
      <code className="block break-all rounded-lg bg-black/50 p-3 font-mono text-xs text-cyber-green">{vector}</code>
      <dl className="mt-3 grid grid-cols-2 gap-2 sm:grid-cols-3">
        {parts.map((part) => {
          const [key, value] = part.split(':');
          return (
            <div key={part} className="rounded-lg border border-cyber-line bg-black/30 px-3 py-2">
              <dt className="text-[0.7rem] uppercase tracking-wider text-cyber-muted">{METRICS[key] ?? key}</dt>
              <dd className="m-0 font-mono text-sm text-cyber-text">
                {key}:{value}
              </dd>
            </div>
          );
        })}
      </dl>
    </div>
  );
}
