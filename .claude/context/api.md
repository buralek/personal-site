# Station API
Our personal site has 2 main parts. Site by itself and project api.

## Station
These apis are for support the station site. They provide information for 4 basic pages of the site(main, hobbies, contacts).

**/station/control-panels** - provides data needed control-panels on main page

**/station/contacts** - provides contacts data. Can be used in main and contacts pages

**/station/hobbies** - provides data about hobbies that is not hardcoded.

## Projects
These apis are more interested. Every project on the project page is a real project with own page and backend. To support it we have a separate huge pack of apis.
**/station/projects** - this is the root. Here can be some GET or GET all apis for projects.
**/station/projects/specific-project** - for every project we have this specific api