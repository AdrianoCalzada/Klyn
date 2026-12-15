create table users (
  id uuid primary key,
  email varchar(320) not null unique,
  display_name varchar(120) not null,
  timezone varchar(64) not null default 'America/Sao_Paulo',
  created_at timestamptz not null default now()
);

create table households (
  id uuid primary key,
  name varchar(120) not null,
  kind varchar(20) not null check (kind in ('PERSONAL')),
  created_at timestamptz not null default now()
);

create table household_members (
  id uuid primary key,
  household_id uuid not null references households(id),
  user_id uuid not null references users(id),
  role varchar(20) not null check (role in ('OWNER', 'MEMBER')),
  status varchar(20) not null check (status in ('ACTIVE')),
  created_at timestamptz not null default now(),
  unique (household_id, user_id)
);

create index idx_household_members_user on household_members(user_id);

create table accounts (
  id uuid primary key,
  household_id uuid not null references households(id),
  name varchar(120) not null,
  type varchar(30) not null check (type in ('CHECKING','SAVINGS','CASH','CREDIT_CARD','WALLET')),
  currency varchar(3) not null default 'BRL',
  opening_balance numeric(19,4) not null default 0,
  created_at timestamptz not null default now(),
  archived_at timestamptz
);

create index idx_accounts_household on accounts(household_id);

create table categories (
  id uuid primary key,
  household_id uuid references households(id),
  name varchar(120) not null,
  kind varchar(20) not null check (kind in ('SYSTEM','CUSTOM')),
  created_at timestamptz not null default now()
);

create index idx_categories_household on categories(household_id);

create table transactions (
  id uuid primary key,
  household_id uuid not null references households(id),
  account_id uuid references accounts(id),
  category_id uuid references categories(id),
  type varchar(20) not null check (type in ('INCOME','EXPENSE')),
  amount numeric(19,4) not null check (amount > 0),
  currency varchar(3) not null default 'BRL',
  occurred_on date not null,
  description varchar(255) not null,
  merchant varchar(255),
  created_at timestamptz not null default now()
);

create index idx_transactions_household_date on transactions(household_id, occurred_on);
create index idx_transactions_account on transactions(account_id);
