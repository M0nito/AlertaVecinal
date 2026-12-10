-- =====================================================
-- Políticas de seguridad de Supabase Storage
-- Bucket: incident-photos (público)
-- Autenticación: tokens de Firebase Auth (Third-Party Auth)
-- Proyecto Firebase: alertavecinal-530eb
-- =====================================================

-- Lectura: cualquiera puede ver las fotos (el bucket es público)
create policy "Fotos: lectura pública"
on storage.objects for select
to anon, authenticated
using ( bucket_id = 'incident-photos' );

-- Subida: solo con token de Firebase de ESTE proyecto y solo en la carpeta del propio usuario
create policy "Fotos: subir en carpeta propia"
on storage.objects for insert
to anon, authenticated
with check (
  bucket_id = 'incident-photos'
  and (select auth.jwt() ->> 'aud') = 'alertavecinal-530eb'
  and (storage.foldername(name))[1] = (select auth.jwt() ->> 'sub')
);

-- Reemplazo (cuando se reintenta una subida): mismas condiciones
create policy "Fotos: reemplazar en carpeta propia"
on storage.objects for update
to anon, authenticated
using (
  bucket_id = 'incident-photos'
  and (select auth.jwt() ->> 'aud') = 'alertavecinal-530eb'
  and (storage.foldername(name))[1] = (select auth.jwt() ->> 'sub')
)
with check (
  bucket_id = 'incident-photos'
  and (select auth.jwt() ->> 'aud') = 'alertavecinal-530eb'
  and (storage.foldername(name))[1] = (select auth.jwt() ->> 'sub')
);