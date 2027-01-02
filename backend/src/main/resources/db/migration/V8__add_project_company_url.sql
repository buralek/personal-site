-- The FE links a project's company name to the company's website.
--
-- Null when the company has no website to link to. The personal site has none,
-- so its row keeps the null that the new column starts with.
alter table projects add column company_url text;

-- Only the initial content. After this, the owner changes a URL through the API.
update projects set company_url = 'https://www.orioninnovation.com/'        where url = 'mobile-ss7-protocol';
update projects set company_url = 'https://www.netcracker.com/'             where url = 'order-entry';
update projects set company_url = 'https://andersenlab.com/'                where url = 'bank-cards-delivery';
update projects set company_url = 'https://jobs.picnic.app/en/about-picnic' where url = 'grocery-warehouse-automation';
update projects set company_url = 'https://ampowr.com/'                     where url = 'energy-management';
update projects set company_url = 'https://www.fugro.com/'                  where url = 'seabed-survey';
