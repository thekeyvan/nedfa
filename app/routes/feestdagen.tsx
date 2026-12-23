import {HolidayScreen} from '@/screens/holiday';
import {SITE} from '../site/lang';
import type {Route} from './+types/feestdagen';

export const meta: Route.MetaFunction = () => [
  {title: 'Kerst & Nieuwjaar in Nederland — Nedfa'},
  {name: 'description', content: 'Leer Nederlandse kerstwoorden en nieuwjaarswensen met Farsi-vertaling, een interactief verhaal en een quiz.'},
  {name: 'robots', content: 'noindex, follow'},
  {tagName: 'link', rel: 'canonical', href: `${SITE}/leren/feestdagen`},
  {name: 'theme-color', content: '#fcfaf6'},
];

export default function Feestdagen() {
  return <HolidayScreen />;
}
