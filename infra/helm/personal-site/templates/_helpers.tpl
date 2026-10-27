{{/*
Labels every object carries. Objects are named by component, not prefixed with
the release: one release lives in one namespace, so a prefix would only
lengthen every kubectl command.
*/}}
{{- define "personal-site.commonLabels" -}}
helm.sh/chart: {{ printf "%s-%s" .Chart.Name .Chart.Version }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
app.kubernetes.io/part-of: personal-site
{{- end }}

{{/* Labels for an object that belongs to no one component: ConfigMaps, Secrets. */}}
{{- define "personal-site.labels" -}}
{{ include "personal-site.commonLabels" . }}
app.kubernetes.io/instance: {{ .Release.Name }}
{{- end }}

{{/*
Labels for a component's workload, Service and pod template: the common ones
plus its selector labels. Call with (dict "root" $ "component" "<name>").
*/}}
{{- define "personal-site.componentLabels" -}}
{{ include "personal-site.commonLabels" .root }}
{{ include "personal-site.selectorLabels" . }}
{{- end }}

{{/*
Selector labels for one component. Call with (dict "root" $ "component" "<name>").
app.kubernetes.io/name is what the log collector maps to Loki's `app` label, so
it must be spelled the same way everywhere — which is why only this helper
writes it.
*/}}
{{- define "personal-site.selectorLabels" -}}
app.kubernetes.io/name: {{ .component }}
app.kubernetes.io/instance: {{ .root.Release.Name }}
{{- end }}

{{/*
`repository:tag` for an app image. Call with (dict "image" .Values.<app>.image
"component" "<name>"). Both parts come only from an environment values file,
so a missing one fails the render naming the key.
*/}}
{{- define "personal-site.imageRef" -}}
{{- $repository := required (printf "%s.image.repository is required" .component) .image.repository -}}
{{- $tag := required (printf "%s.image.tag is required" .component) .image.tag -}}
{{ printf "%s:%s" $repository $tag }}
{{- end }}
