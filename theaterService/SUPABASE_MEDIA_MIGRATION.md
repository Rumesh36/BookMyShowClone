# Supabase Storage for movie artwork

The Theater Service uploads compressed WebP posters and backdrops to a public Supabase Storage bucket. PostgreSQL stores only the public URL once the upload succeeds.

## One-time Supabase setup

1. Open the Theater Supabase project.
2. Go to **Storage** and create a bucket named `movie-media`.
3. Mark the bucket **Public** so React can load public image URLs without exposing a credential.
4. Do not put the service-role key in the frontend or commit it to Git.

## Render environment variables (Theater Service only)

Set these in the Render Theater Service environment:

- `SUPABASE_URL`: the project URL, for example `https://<project-ref>.supabase.co`.
- `SUPABASE_SERVICE_ROLE_KEY`: the server-only service-role key from Supabase API settings.
- `SUPABASE_STORAGE_BUCKET`: `movie-media`.
- `MEDIA_MIGRATION_ENABLED`: `true` for the first migration run.
- `MEDIA_MIGRATION_CLEAR_LEGACY_BYTES`: `false` for the first migration run.

Never add the service-role key to Vercel, React `VITE_*` variables, GitHub, or source code. Customer Service and its Neon `DB_URL` are not involved.

## Safe migration sequence

1. Create the public bucket and configure the three Storage variables above.
2. Deploy Theater Service with `MEDIA_MIGRATION_ENABLED=true` and `MEDIA_MIGRATION_CLEAR_LEGACY_BYTES=false`.
3. The startup runner uploads any existing `posterImage` / `backdropImage` bytes that do not yet have a URL. It writes `posterUrl` / `backdropUrl` to the movie row but retains the original bytes.
4. Check the bucket and the movie API response. Each migrated movie should have public URL fields.
5. After confirming the images load from Supabase Storage, set `MEDIA_MIGRATION_CLEAR_LEGACY_BYTES=true` and redeploy once. The runner clears legacy bytea only for image variants that have a non-empty Storage URL.
6. Set `MEDIA_MIGRATION_ENABLED=false` after cleanup. Keep the Storage credentials configured for future uploads.

The migration is disabled by default. Existing bytea image endpoints remain available as a frontend fallback during rollout.

## New movie uploads

The existing multipart admin endpoints remain unchanged. The backend compresses uploaded images to WebP, uploads them to the bucket, and stores their public URLs in PostgreSQL. React prefers `posterUrl` / `backdropUrl` and falls back to the legacy Theater image endpoint if a URL is absent or fails to load.
