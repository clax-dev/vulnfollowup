import { useCallback, useEffect, useState } from 'react';

import type { Vulnerability, VulnerabilityFilters, VulnerabilityStatus } from '../models/vulnerability.model';
import { ApiError } from '../services/api';
import { changeStatus, getVulnerabilities } from '../services/vulnerability.service';

interface Result {
  key: string; // a qué petición corresponde este resultado
  items: Vulnerability[];
  error: string | null;
}

export interface UseVulnerabilities {
  items: Vulnerability[];
  loading: boolean;
  error: string | null;
  reload: () => void;
  updateStatus: (item: Vulnerability, status: VulnerabilityStatus) => Promise<void>;
}

// Carga el listado y expone las acciones: es el "ViewModel" de la pantalla de listado.
export function useVulnerabilities(filters: VulnerabilityFilters): UseVulnerabilities {
  const { status, severity } = filters;
  const [reloadKey, setReloadKey] = useState(0);
  const [result, setResult] = useState<Result>({ key: '', items: [], error: null });
  const [actionError, setActionError] = useState<string | null>(null);

  // Cada combinación de filtros (o cada recarga) es una petición distinta.
  // Está cargando mientras el último resultado no sea de la petición actual.
  const requestKey = `${status ?? ''}|${severity ?? ''}|${reloadKey}`;
  const loading = result.key !== requestKey;

  useEffect(() => {
    // AbortController: si cambian los filtros o se sale de la pantalla, se cancela la petición anterior
    // (versión React de takeUntilDestroyed / async pipe: evita fugas de memoria).
    const controller = new AbortController();
    getVulnerabilities({ status, severity }, controller.signal)
      .then((items) => setResult({ key: requestKey, items, error: null }))
      .catch((e: unknown) => {
        if (controller.signal.aborted) return;
        const message = e instanceof Error ? e.message : 'Error desconocido';
        setResult((prev) => ({ key: requestKey, items: prev.items, error: message }));
      });
    return () => controller.abort();
  }, [status, severity, requestKey]);

  const reload = useCallback(() => {
    setActionError(null);
    setReloadKey((k) => k + 1);
  }, []);

  const updateStatus = useCallback(async (item: Vulnerability, next: VulnerabilityStatus) => {
    setActionError(null);
    try {
      const updated = await changeStatus(item.id, next, item.version);
      // Inmutabilidad: array NUEVO con .map, nunca modificar el existente.
      setResult((prev) => ({ ...prev, items: prev.items.map((v) => (v.id === updated.id ? updated : v)) }));
    } catch (e) {
      if (e instanceof ApiError && e.status === 409) {
        setActionError('Otro usuario ha modificado esta vulnerabilidad. Se ha recargado la lista.');
        setReloadKey((k) => k + 1);
      } else {
        setActionError(e instanceof Error ? e.message : 'No se pudo cambiar el estado');
      }
    }
  }, []);

  return { items: result.items, loading, error: actionError ?? result.error, reload, updateStatus };
}
