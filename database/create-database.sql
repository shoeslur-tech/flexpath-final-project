create database if not exists flexpath_final;
use flexpath_final;

drop table if exists collection_games, games, collections, roles, users;

create table users (
    username varchar(255) primary key,
    password varchar(255)
);

create table roles (
    username varchar(255) not null,
    role varchar(250) not null,
    primary key (username, role),
    foreign key (username) references users(username) on delete cascade
);


insert into users (username, password) values ('admin', '$2a$10$tBTfzHzjmQVKza3VSa5lsOX6/iL93xPVLlLXYg2FhT6a.jb1o6VDq');
insert into roles (username, role) values ('admin', 'ADMIN');

insert into users (username, password) values ('user', '$2a$10$tBTfzHzjmQVKza3VSa5lsOX6/iL93xPVLlLXYg2FhT6a.jb1o6VDq');
insert into roles (username, role) values ('user', 'USER');


create table games (
    id int primary key auto_increment,
    title varchar(255) not null,
    genre varchar(100) not null,
    platform varchar(100) not null,
    release_year int not null,
    copies_sold int,
    username varchar(255) not null,
    is_public boolean  not null default false,
    foreign key (username) references users(username) on delete cascade
);

create table collections (
    id int primary key auto_increment,
    name varchar(255) not null,
    description varchar(500),
    username varchar(255) not null,
    is_public boolean not null default false,
    created_at datetime not null default current_timestamp,
    foreign key (username) references users(username) on delete cascade
);

create table collection_games (
    collection_id int not null,
    game_id int not null,
    primary key (collection_id, game_id),
    foreign key (collection_id) references collections(id) on delete cascade,
    foreign key (game_id) references games(id) on delete cascade
);

insert into games (title, genre, platform, release_year, copies_sold, username, is_public) 
values ('Skyrim', 'RPG', 'PC', 2011, 65000000, 'user', true),
        ('Minecraft', 'Sandbox', 'PC', 2011, 300000000, 'user', true),
        ('Elden Ring', 'RPG', 'PS5', 2022, 25000000, 'user', false),
        ('Halo 3', 'FPS', 'Xbox 360', 2007, 14000000, 'admin', true),
        ('Red Dead Redemption 2', 'Action', 'PS4', 2018, 65000000, 'admin', false);

insert into collections (name, description, username, is_public)
values ('Favorite RPGs', 'My favorite role-playing games', 'user', true),
        ('Personal Favorites', 'My personal game collection', 'user', false),
        ('Classic Games', 'A collection of classic games', 'admin', true),
        ('Admin Favorites', 'My favorite video games', 'admin', false);

insert into collection_games (collection_id, game_id)
values (2, 1),
        (1, 1),
        (2, 2),
        (2, 3),
        (3, 4),
        (4, 4),
        (4, 5);