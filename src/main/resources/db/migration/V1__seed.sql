create table customer(id int primary key, name varchar(80) not null);
create table purchase(id int primary key, customer_id int not null references customer(id), amount numeric(12,2) not null);
insert into customer select i,'Customer '||i from generate_series(1,100) i;
insert into purchase select i,1+(i%100), (i%50+1)::numeric from generate_series(1,10000) i;
create index purchase_customer on purchase(customer_id);
