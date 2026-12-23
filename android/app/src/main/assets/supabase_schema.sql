-- ============================================================================
-- اسکریپت راه‌اندازی دیتابیس و فضای فایل رایگان Supabase برای اپلیکیشن «سروک» (v3.1.0)
-- راهنما: در پنل Supabase وارد بخش SQL Editor شوید، این متن را Paste و Run کنید.
-- این اسکریپت کاملاً امن (دارای RLS اختصاصی برای هر کاربر) و تکرارپذیر است.
-- ============================================================================

-- ۱) جدول پوشه‌ها
create table if not exists public.sarvak_folders (
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    uuid text not null,
    name text not null default '',
    color_index integer not null default 0,
    sort_order integer not null default 0,
    is_deleted boolean not null default false,
    created_at bigint not null,
    updated_at bigint not null,
    primary key (user_id, uuid)
);

create index if not exists idx_sarvak_folders_updated
    on public.sarvak_folders (user_id, updated_at);

-- ۲) جدول مخاطبان
create table if not exists public.sarvak_contacts (
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    uuid text not null,
    name text not null default '',
    phone text not null default '',
    phone_normalized text not null default '',
    company text not null default '',
    tags text not null default '',
    summary_note text not null default '',
    is_pinned boolean not null default false,
    avatar_color integer not null default 0,
    is_deleted boolean not null default false,
    created_at bigint not null,
    updated_at bigint not null,
    primary key (user_id, uuid)
);

create index if not exists idx_sarvak_contacts_updated
    on public.sarvak_contacts (user_id, updated_at);

-- ۳) جدول یادداشت‌ها، اقدامات، بازخوردها، معاملات و پیوست‌ها
create table if not exists public.sarvak_entries (
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    uuid text not null,
    contact_uuid text not null default 'standalone-notes',
    type text not null default 'note',
    title text not null default '',
    content text not null default '',
    rich_json text,
    folder_uuid text,
    tags_csv text not null default '',
    is_pinned boolean not null default false,
    is_locked boolean not null default false,
    bg_color integer not null default 0,
    amount bigint,
    due_at bigint,
    is_done boolean not null default false,
    sent_via_sms boolean not null default false,
    sms_status text not null default 'none',
    sms_sent_at bigint,
    sms_phone text,
    media_type text,
    media_uuid text,
    media_name text,
    media_duration_ms integer,
    is_deleted boolean not null default false,
    deleted_at bigint,
    created_at bigint not null,
    updated_at bigint not null,
    primary key (user_id, uuid)
);

-- ارتقای ایمن برای پروژه‌های قدیمی‌تر Supabase (نسخه ۳.۱)
alter table public.sarvak_entries add column if not exists rich_json text;

create index if not exists idx_sarvak_entries_updated
    on public.sarvak_entries (user_id, updated_at);

create index if not exists idx_sarvak_entries_contact
    on public.sarvak_entries (user_id, contact_uuid);

-- ۴) فعال‌سازی امنیت سطح ردیف (Row Level Security)
alter table public.sarvak_folders enable row level security;
alter table public.sarvak_contacts enable row level security;
alter table public.sarvak_entries enable row level security;

drop policy if exists "sarvak_folders_owner_all" on public.sarvak_folders;
create policy "sarvak_folders_owner_all"
    on public.sarvak_folders
    for all
    to authenticated
    using (auth.uid() = user_id)
    with check (auth.uid() = user_id);

drop policy if exists "sarvak_contacts_owner_all" on public.sarvak_contacts;
create policy "sarvak_contacts_owner_all"
    on public.sarvak_contacts
    for all
    to authenticated
    using (auth.uid() = user_id)
    with check (auth.uid() = user_id);

drop policy if exists "sarvak_entries_owner_all" on public.sarvak_entries;
create policy "sarvak_entries_owner_all"
    on public.sarvak_entries
    for all
    to authenticated
    using (auth.uid() = user_id)
    with check (auth.uid() = user_id);

-- ۵) باکت خصوصی برای عکس‌ها و ویس‌ها
insert into storage.buckets (id, name, public)
values ('sarvak-media', 'sarvak-media', false)
on conflict (id) do nothing;

drop policy if exists "sarvak_media_select_own" on storage.objects;
create policy "sarvak_media_select_own"
    on storage.objects
    for select
    to authenticated
    using (bucket_id = 'sarvak-media' and (storage.foldername(name))[1] = auth.uid()::text);

drop policy if exists "sarvak_media_insert_own" on storage.objects;
create policy "sarvak_media_insert_own"
    on storage.objects
    for insert
    to authenticated
    with check (bucket_id = 'sarvak-media' and (storage.foldername(name))[1] = auth.uid()::text);

drop policy if exists "sarvak_media_update_own" on storage.objects;
create policy "sarvak_media_update_own"
    on storage.objects
    for update
    to authenticated
    using (bucket_id = 'sarvak-media' and (storage.foldername(name))[1] = auth.uid()::text)
    with check (bucket_id = 'sarvak-media' and (storage.foldername(name))[1] = auth.uid()::text);

drop policy if exists "sarvak_media_delete_own" on storage.objects;
create policy "sarvak_media_delete_own"
    on storage.objects
    for delete
    to authenticated
    using (bucket_id = 'sarvak-media' and (storage.foldername(name))[1] = auth.uid()::text);
